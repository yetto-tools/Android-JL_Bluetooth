@file:OptIn(UnstableApi::class)

package com.umg.earprofiles.audio

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.audio.AudioSink
import androidx.media3.exoplayer.audio.DefaultAudioSink
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Local audio and video player built on Media3 ExoPlayer. The 10-band [eq] runs inside the
 * player's audio pipeline, and the phone's system equalizer is switched off while media plays.
 * The player is shared with [PlaybackService], which keeps playback and controls going in the
 * background.
 */
object FilePlayer {

    val eq = TenBandEq()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var exo: ExoPlayer? = null
    private var appContext: Context? = null

    private val _title = MutableStateFlow<String?>(null)
    val title: StateFlow<String?> = _title.asStateFlow()

    private val _playing = MutableStateFlow(false)
    val playing: StateFlow<Boolean> = _playing.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _hasVideo = MutableStateFlow(false)
    /** True while the current item has a video track, so the UI shows the picture. */
    val hasVideo: StateFlow<Boolean> = _hasVideo.asStateFlow()

    private val _hasMedia = MutableStateFlow(false)
    /** True while a queue is loaded in the player. */
    val hasMedia: StateFlow<Boolean> = _hasMedia.asStateFlow()

    /** The shared player. Created on first use, with the 10-band equalizer in its audio path. */
    @Synchronized
    fun player(context: Context): ExoPlayer {
        exo?.let { return it }
        val app = context.applicationContext
        appContext = app
        val processor = EqAudioProcessor(eq)
        val renderers = object : DefaultRenderersFactory(app) {
            override fun buildAudioSink(
                context: Context,
                enableFloatOutput: Boolean,
                enableAudioTrackPlaybackParams: Boolean
            ): AudioSink? = DefaultAudioSink.Builder(context)
                .setAudioProcessors(arrayOf(processor))
                .setEnableFloatOutput(false)
                .build()
        }
        val player = ExoPlayer.Builder(app, renderers).build()
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _playing.value = isPlaying
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                _title.value = mediaItem?.mediaMetadata?.title?.toString()
                _hasVideo.value = false
            }

            override fun onTimelineChanged(timeline: androidx.media3.common.Timeline, reason: Int) {
                _hasMedia.value = player.mediaItemCount > 0
            }

            override fun onVideoSizeChanged(videoSize: androidx.media3.common.VideoSize) {
                _hasVideo.value = videoSize.width > 0 && videoSize.height > 0
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED || playbackState == Player.STATE_IDLE) {
                    PhoneEqualizer.setEnabled(true)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                _error.value = "Could not play this file: ${error.message}"
            }
        })
        exo = player
        scope.launch {
            while (true) {
                delay(if (player.isPlaying) 250 else 1000)
                _positionMs.value = player.currentPosition.coerceAtLeast(0L)
                _durationMs.value = player.duration.coerceAtLeast(0L)
            }
        }
        return player
    }

    /** Plays one item, replacing the queue. */
    fun play(context: Context, uri: Uri, name: String?) = playAll(context, listOf(uri to name), 0)

    /** Plays [items] in order, starting at [startIndex]. */
    fun playAll(context: Context, items: List<Pair<Uri, String?>>, startIndex: Int = 0) {
        if (items.isEmpty()) return
        val player = player(context)
        _error.value = null
        PhoneEqualizer.setEnabled(false)
        player.setMediaItems(items.map { (uri, name) ->
            MediaItem.Builder()
                .setUri(uri)
                .setMediaMetadata(MediaMetadata.Builder().setTitle(name ?: "Media").build())
                .build()
        }, startIndex, 0L)
        player.prepare()
        player.play()
        // Keep the session alive in the background (notification and lock-screen controls).
        context.applicationContext.startService(Intent(context.applicationContext, PlaybackService::class.java))
    }

    /** Plays one streamed track (YouTube audio) through the shared player, with a media notification. */
    fun playStream(context: Context, source: androidx.media3.exoplayer.source.MediaSource, startMs: Long): ExoPlayer {
        val player = player(context)
        _error.value = null
        PhoneEqualizer.setEnabled(false)
        player.setMediaSource(source, startMs)
        player.prepare()
        player.play()
        context.applicationContext.startService(Intent(context.applicationContext, PlaybackService::class.java))
        return player
    }

    /** Pauses or resumes. Does nothing when no media is loaded. */
    fun togglePause() {
        val player = exo ?: return
        if (player.isPlaying) player.pause() else player.play()
    }

    fun next() { exo?.seekToNextMediaItem() }

    fun previous() { exo?.seekToPreviousMediaItem() }

    /** Moves playback to [ms] in the current item. */
    fun seekTo(ms: Long) { exo?.seekTo(ms.coerceAtLeast(0L)) }

    fun stop() {
        exo?.stop()
        exo?.clearMediaItems()
        _title.value = null
        _positionMs.value = 0L
        _durationMs.value = 0L
        _hasVideo.value = false
        PhoneEqualizer.setEnabled(true)
    }
}
