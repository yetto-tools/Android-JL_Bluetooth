package com.umg.earprofiles.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Plays a repeating test tone through the phone's audio output, one band frequency at a time,
 * so the effect of the equalizer can be heard on the earphones.
 */
object TestTone {

    private const val RATE = 44_100
    private val FREQS_HZ = intArrayOf(60, 230, 910, 3600, 14000)
    private const val SEGMENT_SECONDS = 2.0

    private var track: AudioTrack? = null
    private var thread: Thread? = null

    @Volatile
    private var running = false

    private val _playing = MutableStateFlow(false)
    val playing: StateFlow<Boolean> = _playing.asStateFlow()

    @Synchronized
    fun start() {
        if (running) return
        val minBuffer = AudioTrack.getMinBufferSize(RATE, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val audioTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .build()
            )
            .setBufferSizeInBytes(minBuffer * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        track = audioTrack
        running = true
        _playing.value = true
        audioTrack.play()
        thread = Thread({ generateLoop(audioTrack) }, "eq-test-tone").apply { start() }
    }

    @Synchronized
    fun stop() {
        running = false
        thread?.join(1_000)
        thread = null
        track?.let {
            it.stop()
            it.release()
        }
        track = null
        _playing.value = false
    }

    private fun generateLoop(audioTrack: AudioTrack) {
        val segmentFrames = (RATE * SEGMENT_SECONDS).toInt()
        val fadeFrames = RATE / 50 // 20 ms fade in/out at each segment edge, avoids clicks
        val chunk = ShortArray(1024)
        var sample = 0L
        while (running) {
            for (i in chunk.indices) {
                val segment = ((sample / segmentFrames) % FREQS_HZ.size).toInt()
                val pos = (sample % segmentFrames).toInt()
                val envelope = minOf(1.0, pos.toDouble() / fadeFrames, (segmentFrames - pos).toDouble() / fadeFrames)
                val t = sample.toDouble() / RATE
                val value = 0.4 * envelope * Math.sin(2.0 * Math.PI * FREQS_HZ[segment] * t)
                chunk[i] = (value * Short.MAX_VALUE).toInt().toShort()
                sample++
            }
            if (audioTrack.write(chunk, 0, chunk.size) < 0) break
        }
    }
}
