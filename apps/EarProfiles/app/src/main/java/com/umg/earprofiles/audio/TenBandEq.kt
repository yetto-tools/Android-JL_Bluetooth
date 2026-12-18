package com.umg.earprofiles.audio

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin

/** One peaking filter (RBJ audio EQ cookbook) with its own state for each channel. */
private class Biquad {
    private var b0 = 1.0
    private var b1 = 0.0
    private var b2 = 0.0
    private var a1 = 0.0
    private var a2 = 0.0
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0

    fun setPeaking(sampleRate: Int, freqHz: Double, q: Double, gainDb: Double) {
        val a = 10.0.pow(gainDb / 40.0)
        val w0 = 2 * PI * freqHz / sampleRate
        val alpha = sin(w0) / (2 * q)
        val cosW = cos(w0)
        val a0 = 1 + alpha / a
        b0 = (1 + alpha * a) / a0
        b1 = (-2 * cosW) / a0
        b2 = (1 - alpha * a) / a0
        a1 = (-2 * cosW) / a0
        a2 = (1 - alpha / a) / a0
    }

    fun process(x: Double): Double {
        val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
        x2 = x1
        x1 = x
        y2 = y1
        y1 = y
        return y
    }
}

/**
 * A 10-band graphic equalizer applied in software to 16-bit PCM. Each band is a peaking filter
 * with a Q of about one octave. Gains are in dB, limited to -12..+12.
 */
class TenBandEq {

    val frequencies = intArrayOf(31, 62, 125, 250, 500, 1000, 2000, 4000, 8000, 16000)

    private val gains = IntArray(frequencies.size)
    private val _gainsDb = MutableStateFlow(List(frequencies.size) { 0 })
    val gainsDb: StateFlow<List<Int>> = _gainsDb.asStateFlow()

    private var sampleRate = 44100
    private var channels = 2
    private var filters: Array<Array<Biquad>> = emptyArray()

    /** Prepares the filters for a stream with this sample rate and channel count. */
    @Synchronized
    fun prepare(sampleRate: Int, channels: Int) {
        this.sampleRate = sampleRate
        this.channels = channels
        filters = Array(channels) { Array(frequencies.size) { Biquad() } }
        for (band in frequencies.indices) updateBand(band)
    }

    @Synchronized
    fun setGain(index: Int, db: Int) {
        gains[index] = db.coerceIn(-12, 12)
        _gainsDb.value = gains.toList()
        if (filters.isNotEmpty()) updateBand(index)
    }

    @Synchronized
    fun reset() {
        for (i in gains.indices) setGain(i, 0)
    }

    private fun updateBand(band: Int) {
        val freq = frequencies[band].toDouble()
        // Bands at or above the Nyquist frequency cannot be filtered; they stay flat.
        val gain = if (freq < sampleRate / 2.0) gains[band].toDouble() else 0.0
        for (channel in filters) channel[band].setPeaking(sampleRate, freq, 1.4, gain)
    }

    /** Filters interleaved 16-bit samples in place. */
    @Synchronized
    fun process(buffer: ShortArray) {
        if (filters.isEmpty()) return
        var i = 0
        while (i + channels <= buffer.size) {
            for (ch in 0 until channels) {
                var x = buffer[i + ch] / 32768.0
                for (band in frequencies.indices) x = filters[ch][band].process(x)
                buffer[i + ch] = (x * 32767.0).coerceIn(-32768.0, 32767.0).toInt().toShort()
            }
            i += channels
        }
    }
}
