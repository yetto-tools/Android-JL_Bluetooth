package com.umg.earprofiles.audio

import kotlin.math.ln
import kotlin.math.roundToInt

/**
 * Built-in equalizer presets. Each preset is defined by frequency, so it works with any
 * number of bands the phone reports (typically 5).
 */
object EqPresets {

    class Preset(val name: String, private val gainAtHz: (Int) -> Int) {
        fun gainsFor(centersHz: List<Int>): List<Int> = centersHz.map { gainAtHz(it) }
    }

    /**
     * Harman over-ear 2018 target curve, from the AutoEq target file (raw column, normalized at 1 kHz).
     * Sampled at key frequencies (Hz to dB, rounded) and interpolated on a log-frequency scale.
     * It is a headphone target: on the phone speaker it is only an approximation.
     */
    private val HARMAN_TARGET = listOf(
        60 to 3, 100 to 1, 230 to -2, 500 to -1, 1000 to 0, 2000 to 5, 3000 to 8,
        3600 to 9, 5000 to 6, 7000 to 4, 10000 to -1, 14000 to -7, 18000 to -14
    )

    /**
     * Cinema 5.1 target from the reference table (dB, by frequency range). The 12-20 kHz row
     * was missing from the reference, so the last value (-3 dB at 8 kHz) holds above that.
     */
    private val CINEMA_TARGET = listOf(
        20 to 6, 60 to 6, 100 to 3, 225 to 2, 750 to 0, 1000 to 0, 3000 to -2, 8000 to -3
    )

    private fun interpolateDb(points: List<Pair<Int, Int>>, hz: Int): Int {
        val first = points.first()
        val last = points.last()
        if (hz <= first.first) return first.second
        if (hz >= last.first) return last.second
        val (lowHz, lowDb) = points.last { it.first <= hz }
        val (highHz, highDb) = points.first { it.first > hz }
        val t = (ln(hz.toDouble()) - ln(lowHz.toDouble())) / (ln(highHz.toDouble()) - ln(lowHz.toDouble()))
        return (lowDb + t * (highDb - lowDb)).roundToInt()
    }

    val all: List<Preset> = listOf(
        Preset("Flat") { 0 },
        Preset("Bass boost") { hz -> when { hz <= 250 -> 6; hz <= 1000 -> 3; else -> 0 } },
        Preset("Treble boost") { hz -> when { hz >= 4000 -> 5; hz >= 1000 -> 2; else -> 0 } },
        Preset("Vocal") { hz -> when { hz < 250 -> -2; hz in 800..4000 -> 4; else -> 0 } },
        Preset("Rock") { hz -> when { hz <= 250 || hz >= 4000 -> 5; hz in 500..2000 -> -2; else -> 1 } },
        Preset("Harman target") { hz -> interpolateDb(HARMAN_TARGET, hz) },
        Preset("Cinema 5.1") { hz -> interpolateDb(CINEMA_TARGET, hz) }
    )
}
