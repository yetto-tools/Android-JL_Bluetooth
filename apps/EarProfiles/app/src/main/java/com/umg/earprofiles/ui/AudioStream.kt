package com.umg.earprofiles.ui

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.background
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
import kotlinx.coroutines.sync.withLock
import android.content.Intent
import com.umg.earprofiles.audio.FilePlayer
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

private const val DIRECT_UA = "Mozilla/5.0 (Macintosh; Intel Mac OS X 15_7_3) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/26.0 Safari/605.1.15"
@Volatile private var visitorData: String? = null

private fun postJson(url: String, body: JSONObject, headers: Map<String, String>): JSONObject {
    val connection = java.net.URL(url).openConnection() as java.net.HttpURLConnection
    try {
        connection.requestMethod = "POST"
        connection.connectTimeout = 10_000
        connection.readTimeout = 15_000
        connection.doOutput = true
        connection.setRequestProperty("Content-Type", "application/json")
        headers.forEach { (name, value) -> connection.setRequestProperty(name, value) }
        connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
        check(connection.responseCode in 200..299) { "HTTP ${connection.responseCode}" }
        return JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
    } finally { connection.disconnect() }
}

/** A visitor id is required by the player endpoint; any youtubei answer carries one. */
private fun visitor(): String = visitorData ?: run {
    val web = JSONObject().put("client", JSONObject().put("clientName", "WEB").put("clientVersion", "2.20260114.08.00").put("hl", "es").put("gl", "GT"))
    val answer = postJson("https://www.youtube.com/youtubei/v1/search?prettyPrint=false",
        JSONObject().put("context", web).put("query", "a"), mapOf("User-Agent" to "Mozilla/5.0"))
    answer.getJSONObject("responseContext").getString("visitorData").also { visitorData = it }
}

/** Best audio-only stream straight from the player endpoint (same client yt-dlp ends up using). */
private suspend fun directAudio(id: String): StreamSource = withContext(Dispatchers.IO) {
    val visitor = visitor()
    val client = JSONObject().put("clientName", "VISIONOS").put("clientVersion", "1.02").put("deviceMake", "Apple")
        .put("deviceModel", "RealityDevice17,1").put("userAgent", DIRECT_UA).put("osName", "visionOS")
        .put("osVersion", "26.5.23O471").put("hl", "es").put("gl", "GT").put("visitorData", visitor)
    val answer = postJson("https://www.youtube.com/youtubei/v1/player?prettyPrint=false",
        JSONObject().put("context", JSONObject().put("client", client)).put("videoId", id)
            .put("contentCheckOk", true).put("racyCheckOk", true),
        mapOf("User-Agent" to DIRECT_UA, "X-YouTube-Client-Name" to "101", "X-YouTube-Client-Version" to "1.02",
            "Origin" to "https://www.youtube.com", "X-Goog-Visitor-Id" to visitor))
    val status = answer.optJSONObject("playabilityStatus")?.optString("status")
    check(status == "OK") { "playability $status" }
    val formats = answer.getJSONObject("streamingData").getJSONArray("adaptiveFormats")
    var best: JSONObject? = null
    for (index in 0 until formats.length()) {
        val format = formats.getJSONObject(index)
        if (!format.optString("mimeType").startsWith("audio/") || !format.has("url")) continue
        if (best == null || format.optInt("bitrate") > best.optInt("bitrate")) best = format
    }
    val chosen = checkNotNull(best) { "no audio format" }
    val url = chosen.getString("url")
    check(url.startsWith("https://"))
    StreamSource(url, mapOf("User-Agent" to DIRECT_UA), chosen.optString("contentLength").toLongOrNull() ?: -1)
}

private class Resolved(val at: Long, val sources: List<StreamSource>)
private val resolvedCache = java.util.concurrent.ConcurrentHashMap<String, Resolved>()

/** Direct URLs stay valid for hours; reuse them for a while so switching modes is instant. */
private suspend fun resolveStreams(context: Context, id: String, audioOnly: Boolean, careful: Boolean): List<StreamSource> {
    val key = "$id/$audioOnly"
    if (careful) resolvedCache.remove(key)
    resolvedCache[key]?.let { if (System.currentTimeMillis() - it.at < 20 * 60_000) return it.sources }
    val started = System.currentTimeMillis()
    // Audio: ask YouTube directly (about a second). yt-dlp, which needs ~30 s on the phone, is only the fallback.
    val direct = if (audioOnly && !careful) try { directAudio(id) } catch (e: CancellationException) { throw e } catch (e: Exception) {
        android.util.Log.w("NativeStream", "Direct lookup failed: " + e.javaClass.simpleName + " " + (e.message ?: ""))
        null
    } else null
    // Fast path without per-format probing; a retry after an error pays for --check-formats.
    val sources = if (direct != null) listOf(direct) else lookupStreams(context, id, audioOnly, check = careful)
    android.util.Log.i("NativeStream", "Resolved in ${System.currentTimeMillis() - started} ms")
    resolvedCache[key] = Resolved(System.currentTimeMillis(), sources)
    return sources
}

private suspend fun lookupStreams(context: Context, id: String, audioOnly: Boolean, check: Boolean) = withContext(Dispatchers.IO) {
    val engine = freshEngine(context.applicationContext)
    val request = YoutubeDLRequest("https://www.youtube.com/watch?v=$id").apply {
        addOption("--no-playlist")
        addOption("--skip-download")
        addOption("--no-warnings")
        if (check) addOption("--check-formats")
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
internal fun NativeStream(id: String, progress: LongArray, audioOnly: Boolean, fullscreen: Boolean, onEnded: () -> Unit = {},
    title: String = "", artist: String = "", art: String = "", speed: Float = 1f, onSpeed: (Float) -> Unit = {}, toggle: () -> Unit) {
    val ended by rememberUpdatedState(onEnded)
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var retry by remember(id) { mutableIntStateOf(0) }
    var failed by remember(id, retry) { mutableStateOf(false) }
    var source by remember(id, retry) { mutableStateOf<List<StreamSource>?>(null) }
    LaunchedEffect(id, retry) {
        try {
            // A stuck lookup ends in the error state (with a way out) instead of an endless spinner.
            val resolved = withTimeoutOrNull(60_000) { resolveStreams(context, id, audioOnly, careful = retry > 0) }
            if (resolved == null) failed = true else source = resolved
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            android.util.Log.w("NativeStream", "Stream lookup failed: " + e.javaClass.simpleName)
            failed = true
        }
    }
    // Audio-only keeps the exact footprint of the video, so nothing shifts when switching modes.
    Column(
        Modifier.fillMaxWidth().then(
            if (audioOnly) Modifier.heightIn(min = 200.dp).aspectRatio(16f / 9f).background(androidx.compose.ui.graphics.Color.Black)
            else Modifier.padding(12.dp)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (audioOnly) Arrangement.Center else Arrangement.Top
    ) {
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
                // Audio goes through the shared player and its media session, so it survives leaving the app.
                val exo = remember(stream) { if (audioOnly) FilePlayer.player(context) else ExoPlayer.Builder(context).build() }
                DisposableEffect(exo, lifecycle) {
                    val listener = object : Player.Listener {
                        override fun onPlaybackStateChanged(state: Int) {
                            if (state == Player.STATE_ENDED) ended()
                        }
                        override fun onPlayerError(error: PlaybackException) {
                            val code = (error.cause as? androidx.media3.datasource.HttpDataSource.InvalidResponseCodeException)?.responseCode
                            android.util.Log.w("NativeStream", error.errorCodeName + (if (code != null) " http=$code" else ""))
                            // A direct URL can be refused; the first failure falls back to yt-dlp on its own.
                            if (audioOnly && retry == 0) retry++ else failed = true
                        }
                    }
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_PAUSE && !audioOnly) exo.pause()
                    }
                    lifecycle.addObserver(observer)
                    exo.addListener(listener)
                    val meta = androidx.media3.common.MediaMetadata.Builder().setTitle(title).setArtist(artist)
                        .apply { if (art.isNotEmpty()) setArtworkUri(Uri.parse(art)) }.build()
                    val sources = stream.map { track ->
                        val http = DefaultHttpDataSource.Factory().setDefaultRequestProperties(track.headers)
                        val factory = DataSource.Factory {
                            val source = http.createDataSource()
                            if (track.bytes > 0) RangeSource(source, track.bytes) else source
                        }
                        ProgressiveMediaSource.Factory(factory).createMediaSource(MediaItem.Builder().setUri(track.url).setMediaMetadata(meta).build())
                    }
                    if (audioOnly) {
                        askForNotifications(context)
                        FilePlayer.playStream(context, sources.first(), progress[0])
                    } else {
                        exo.setMediaSource(MergingMediaSource(*sources.toTypedArray()), progress[0])
                        exo.prepare()
                        exo.playWhenReady = lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
                    }
                    onDispose {
                        // Keep the last known spot when this player never got going (would overwrite it with 0).
                        if (exo.playbackState != Player.STATE_IDLE && exo.currentPosition > 0) progress[0] = exo.currentPosition
                        lifecycle.removeObserver(observer)
                        exo.removeListener(listener)
                        if (audioOnly) { exo.setPlaybackSpeed(1f); FilePlayer.stop() } else exo.release()
                    }
                }
                LaunchedEffect(exo, speed) { exo.setPlaybackSpeed(speed) }
                if (!audioOnly) AndroidView(factory = { PlayerView(it) },
                    update = { view ->
                        view.player = exo
                        view.setFullscreenButtonClickListener { toggle() }
                    }, onRelease = { it.player = null },
                    modifier = if (fullscreen) Modifier.fillMaxSize() else Modifier.fillMaxWidth().aspectRatio(16f / 9f))
                else Box(Modifier.fillMaxSize()) {
                    if (art.isNotEmpty()) coil.compose.AsyncImage(art, null, Modifier.fillMaxSize().alpha(.3f),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                    Surface(Modifier.align(Alignment.TopStart).padding(12.dp), color = androidx.compose.ui.graphics.Color.Black.copy(alpha = .65f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(50)) {
                        Text("♪  Solo audio", Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge)
                    }
                    var speedMenu by remember { mutableStateOf(false) }
                    Box(Modifier.align(Alignment.TopEnd).padding(12.dp)) {
                        Surface(onClick = { speedMenu = true }, color = androidx.compose.ui.graphics.Color.Black.copy(alpha = .65f),
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(50)) {
                            Text(if (speed == 1f) "1x" else "${speed}x", Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelLarge)
                        }
                        DropdownMenu(speedMenu, { speedMenu = false }) {
                            listOf(.5f, .75f, 1f, 1.25f, 1.5f, 1.75f, 2f).forEach { value ->
                                DropdownMenuItem(
                                    text = { Text(if (value == 1f) "Normal" else "${value}x",
                                        fontWeight = if (value == speed) androidx.compose.ui.text.font.FontWeight.Bold else null) },
                                    onClick = { onSpeed(value); speedMenu = false })
                            }
                        }
                    }
                    AndroidView(factory = { PlayerControlView(it).apply { showTimeoutMs = 0 } },
                        update = { it.player = exo; it.show() }, onRelease = { it.player = null },
                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(104.dp)
                            .background(androidx.compose.ui.graphics.Color.Black.copy(alpha = .5f)))
                }
            }
        }
    }
}

private var askedNotifications = false

/** Android 13+ hides the media notification until the user allows notifications; ask once. */
private fun askForNotifications(context: Context) {
    if (askedNotifications || android.os.Build.VERSION.SDK_INT < 33) return
    askedNotifications = true
    val activity = generateSequence(context) { (it as? android.content.ContextWrapper)?.baseContext }
        .filterIsInstance<android.app.Activity>().firstOrNull() ?: return
    if (activity.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED)
        activity.requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 7)
}

private val engineLock = kotlinx.coroutines.sync.Mutex()

/**
 * The yt-dlp bundled with the library goes stale: YouTube changes its protections and old extractors
 * get HTTP 403 on the media URLs. Refresh it from the official releases, at most once a day.
 */
private suspend fun freshEngine(app: Context): YoutubeDL = engineLock.withLock {
    val engine = YoutubeDL.getInstance()
    engine.init(app)
    val prefs = app.getSharedPreferences("ytdlp", Context.MODE_PRIVATE)
    val now = System.currentTimeMillis()
    if (now - prefs.getLong("checked", 0L) > 24L * 60 * 60 * 1000) {
        try {
            val status = engine.updateYoutubeDL(app, YoutubeDL.UpdateChannel.STABLE)
            android.util.Log.i("NativeStream", "yt-dlp update: $status, version ${engine.version(app)}")
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (e: Exception) {
            android.util.Log.w("NativeStream", "yt-dlp update failed: " + e.javaClass.simpleName)
        }
        prefs.edit().putLong("checked", now).apply()
    }
    engine
}

/** Updates and initialises yt-dlp ahead of the first video that needs it. */
internal suspend fun warmUpEngine(context: Context) = withContext(Dispatchers.IO) {
    try { freshEngine(context) } catch (cancelled: CancellationException) { throw cancelled } catch (_: Exception) {}
}
