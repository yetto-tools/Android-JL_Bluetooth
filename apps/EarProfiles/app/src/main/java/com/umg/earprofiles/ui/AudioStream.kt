package com.umg.earprofiles.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.common.C
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.ui.PlayerView
import androidx.media3.ui.PlayerControlView
import com.yausername.youtubedl_android.YoutubeDL
import com.yausername.youtubedl_android.YoutubeDLRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import android.content.Intent
import android.net.Uri
import org.json.JSONObject

private data class StreamSource(val url: String, val headers: Map<String, String>, val bytes: Long)

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
private class RangeSource(private val http: DataSource, private val bytes: Long) : DataSource by http {
    private lateinit var request: DataSpec
    private var offset = 0L
    private var remaining = 0L
    private var chunk = 0L

    override fun open(dataSpec: DataSpec): Long {
        request = dataSpec
        offset = 0
        remaining = bytes - dataSpec.position
        if (dataSpec.length != C.LENGTH_UNSET.toLong()) remaining = minOf(remaining, dataSpec.length)
        if (remaining > 0) openChunk()
        return remaining.coerceAtLeast(0)
    }

    private fun openChunk() {
        chunk = minOf(remaining, 2L * 1024 * 1024)
        http.open(request.subrange(offset, chunk))
    }

    override fun read(buffer: ByteArray, start: Int, length: Int): Int {
        if (length == 0) return 0
        if (remaining <= 0) return C.RESULT_END_OF_INPUT
        if (chunk == 0L) {
            http.close()
            openChunk()
        }
        val count = http.read(buffer, start, minOf(length, chunk.toInt()))
        if (count > 0) {
            offset += count
            remaining -= count
            chunk -= count
        }
        return count
    }
}

private suspend fun resolveStreams(context: Context, id: String, audioOnly: Boolean) = withContext(Dispatchers.IO) {
    val engine = YoutubeDL.getInstance()
    engine.init(context.applicationContext)
    val request = YoutubeDLRequest("https://www.youtube.com/watch?v=$id").apply {
        addOption("--no-playlist")
        addOption("--skip-download")
        addOption("--no-warnings")
        addOption("--check-formats")
        addOption("--extractor-args", "youtube:player_client=android_sdkless")
        addOption("--socket-timeout", "12")
        addOption("-f", if (audioOnly) "bestaudio[protocol=https][vcodec=none]" else
            "bestvideo[protocol=https][vcodec^=avc][height<=720]+bestaudio[protocol=https]/best[protocol=https]")
        addOption("--dump-single-json")
    }
    val info = JSONObject(engine.execute(request).out.trim())
    val tracks = info.optJSONArray("requested_formats")
    List(tracks?.length() ?: 1) { index ->
        val track = tracks?.getJSONObject(index) ?: info
        val url = track.getString("url")
        check(url.startsWith("https://"))
        if (audioOnly) check(track.getString("vcodec") == "none" && track.getString("acodec") != "none")
        val headers = track.optJSONObject("http_headers") ?: JSONObject()
        StreamSource(url, headers.keys().asSequence().associateWith { headers.getString(it) }, track.optLong("filesize", -1))
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
internal fun NativeStream(id: String, progress: LongArray, audioOnly: Boolean, fullscreen: Boolean, onEnded: () -> Unit = {}, toggle: () -> Unit) {
    val ended by rememberUpdatedState(onEnded)
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var retry by remember(id) { mutableIntStateOf(0) }
    var failed by remember(id, retry) { mutableStateOf(false) }
    var source by remember(id, retry) { mutableStateOf<List<StreamSource>?>(null) }
    LaunchedEffect(id, retry) {
        try {
            // A stuck lookup ends in the error state (with a way out) instead of an endless spinner.
            val resolved = withTimeoutOrNull(40_000) { resolveStreams(context, id, audioOnly) }
            if (resolved == null) failed = true else source = resolved
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            android.util.Log.w("NativeStream", "Stream lookup failed: " + e.javaClass.simpleName)
            failed = true
        }
    }
    Column(Modifier.fillMaxWidth().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        val stream = source
        when {
            failed -> {
                Text(if (audioOnly) "No se pudo reproducir la pista de audio." else "No se pudo cargar el video.",
                    style = MaterialTheme.typography.titleSmall)
                Text("YouTube no permite reproducir este video dentro de la app.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { retry++ }) { Text("Reintentar") }
                    Button(onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$id"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    }) { Text("Abrir en YouTube") }
                }
            }
            stream == null -> {
                LinearProgressIndicator()
                Text(if (audioOnly) "Preparando audio…" else "Preparando el reproductor alternativo…")
            }
            else -> {
                val exo = remember(stream) { ExoPlayer.Builder(context).build() }
                DisposableEffect(exo, lifecycle) {
                    val listener = object : Player.Listener {
                        override fun onPlaybackStateChanged(state: Int) {
                            if (state == Player.STATE_ENDED) ended()
                        }
                        override fun onPlayerError(error: PlaybackException) {
                            android.util.Log.w("NativeStream", error.errorCodeName)
                            failed = true
                        }
                    }
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_PAUSE) exo.pause()
                    }
                    lifecycle.addObserver(observer)
                    exo.addListener(listener)
                    val sources = stream.map { track ->
                        val http = DefaultHttpDataSource.Factory().setDefaultRequestProperties(track.headers)
                        val factory = DataSource.Factory {
                            val source = http.createDataSource()
                            if (track.bytes > 0) RangeSource(source, track.bytes) else source
                        }
                        ProgressiveMediaSource.Factory(factory).createMediaSource(MediaItem.fromUri(track.url))
                    }
                    exo.setMediaSource(MergingMediaSource(*sources.toTypedArray()), progress[0])
                    exo.prepare()
                    exo.playWhenReady = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                    onDispose {
                        progress[0] = exo.currentPosition
                        lifecycle.removeObserver(observer)
                        exo.removeListener(listener)
                        exo.release()
                    }
                }
                if (!audioOnly) AndroidView(factory = { PlayerView(it) },
                    update = { view ->
                        view.player = exo
                        view.setFullscreenButtonClickListener { toggle() }
                    }, onRelease = { it.player = null },
                    modifier = if (fullscreen) Modifier.fillMaxSize() else Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                else AndroidView(factory = { PlayerControlView(it).apply { showTimeoutMs = 0 } },
                    update = { it.player = exo; it.show() }, onRelease = { it.player = null },
                    modifier = Modifier.fillMaxWidth().height(104.dp))
            }
        }
    }
}
