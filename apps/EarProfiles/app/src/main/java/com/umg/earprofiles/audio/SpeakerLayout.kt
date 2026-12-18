package com.umg.earprofiles.audio

import android.media.audiofx.Virtualizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Speaker layout choices. A phone cannot change its real speaker channels, so:
 *  - 2.0: normal stereo.
 *  - 2.1: stereo plus extra bass in the bands at or below 250 Hz (an approximation of a subwoofer).
 *  - 5.1 / 7.1: virtual surround through the Virtualizer effect on the stereo output.
 */
object SpeakerLayout {

    enum class Layout(val label: String, val virtualStrength: Int, val bassLiftDb: Int) {
        STEREO("2.0", 0, 0),
        SUB("2.1", 0, 3),
        SURROUND_51("5.1", 700, 0),
        SURROUND_71("7.1", 1000, 0)
    }

    private const val BASS_LIMIT_HZ = 250

    private var virtualizer: Virtualizer? = null
    private var liftDb = 0

    private val _current = MutableStateFlow(Layout.STEREO)
    val current: StateFlow<Layout> = _current.asStateFlow()

    private val _virtualSupported = MutableStateFlow(true)
    /** False when this phone does not offer the virtual surround effect. */
    val virtualSupported: StateFlow<Boolean> = _virtualSupported.asStateFlow()

    /** Applies [layout] and saves it. Removes the previous bass lift before adding the new one. */
    @Synchronized
    fun select(layout: Layout) {
        PhoneEqualizer.start()
        applyVirtual(layout)

        // Bass lift: remove the previous one, then apply the new one to the low bands.
        val centers = PhoneEqualizer.centersHz.value
        if (liftDb != 0) shiftLowBands(centers, -liftDb)
        liftDb = layout.bassLiftDb
        if (liftDb != 0) shiftLowBands(centers, liftDb)

        _current.value = layout
        EqStore.saveLayout(layout.name)
    }

    /**
     * Restores a saved [layout] after a restart. The bands were already saved with their lift,
     * so the lift is not applied again here.
     */
    @Synchronized
    fun restore(layout: Layout) {
        _current.value = layout
        liftDb = layout.bassLiftDb
        applyVirtual(layout)
    }

    private fun applyVirtual(layout: Layout) {
        val v = try {
            virtualizer ?: Virtualizer(0, 0).also { virtualizer = it }
        } catch (e: Exception) {
            null
        }
        if (v == null) {
            _virtualSupported.value = layout.virtualStrength == 0
        } else if (layout.virtualStrength > 0 && !v.strengthSupported) {
            _virtualSupported.value = false
            v.enabled = false
        } else {
            _virtualSupported.value = true
            v.enabled = layout.virtualStrength > 0
            if (layout.virtualStrength > 0) v.setStrength(layout.virtualStrength.toShort())
        }
    }

    private fun shiftLowBands(centers: List<Int>, deltaDb: Int) {
        val gains = PhoneEqualizer.gainsDb.value
        centers.indices
            .filter { it < gains.size && centers[it] <= BASS_LIMIT_HZ }
            .forEach { i -> PhoneEqualizer.setBand(i, gains[i] + deltaDb) }
    }
}
