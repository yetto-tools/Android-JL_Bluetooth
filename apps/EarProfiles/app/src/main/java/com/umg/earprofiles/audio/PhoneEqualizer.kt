package com.umg.earprofiles.audio

import android.media.audiofx.Equalizer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Equalizer applied on the phone's audio output (session 0 = global mix).
 * Applies to the whole phone audio output (speaker, wired or Bluetooth), not only earphones.
 * It does not use the RCSP protocol.
 * Gains are handled in dB for the UI; Android stores them in millibels.
 */
object PhoneEqualizer {

    private var eq: Equalizer? = null

    private val _centersHz = MutableStateFlow<List<Int>>(emptyList())
    val centersHz: StateFlow<List<Int>> = _centersHz.asStateFlow()

    private val _gainsDb = MutableStateFlow<List<Int>>(emptyList())
    val gainsDb: StateFlow<List<Int>> = _gainsDb.asStateFlow()

    private val _range = MutableStateFlow(-12 to 12)
    val range: StateFlow<Pair<Int, Int>> = _range.asStateFlow()

    /** Last confirmed gains (the "Keep" state). Changes made after this are a preview. */
    private val _confirmed = MutableStateFlow<List<Int>>(emptyList())
    val confirmed: StateFlow<List<Int>> = _confirmed.asStateFlow()

    private val _activePreset = MutableStateFlow<String?>(null)
    /** Name of the preset last applied, or null when the bands were edited by hand. */
    val activePreset: StateFlow<String?> = _activePreset.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    /** Creates the effect if needed and reads the band layout of this phone. */
    @Synchronized
    fun start() {
        if (eq != null) return
        try {
            val effect = Equalizer(0, 0)
            effect.enabled = true
            eq = effect
            val minDb = effect.bandLevelRange[0] / 100
            val maxDb = effect.bandLevelRange[1] / 100
            _range.value = minDb to maxDb
            _centersHz.value = (0 until effect.numberOfBands).map { effect.getCenterFreq(it.toShort()) / 1000 }
            _gainsDb.value = (0 until effect.numberOfBands).map { effect.getBandLevel(it.toShort()) / 100 }
            _confirmed.value = _gainsDb.value
            _error.value = null
        } catch (e: Exception) {
            _error.value = "The phone equalizer is not available: ${e.message}"
        }
    }

    fun setBand(index: Int, db: Int) {
        _activePreset.value = null
        val effect = eq ?: return
        val clamped = db.coerceIn(_range.value.first, _range.value.second)
        effect.setBandLevel(index.toShort(), (clamped * 100).toShort())
        _gainsDb.value = _gainsDb.value.toMutableList().also { it[index] = clamped }
    }

    /** Previews a built-in preset. It is not confirmed: the user still uses Keep or Revert. */
    fun applyPreset(preset: EqPresets.Preset) {
        start()
        applyGains(preset.gainsFor(_centersHz.value))
        _activePreset.value = preset.name
    }

    fun applyGains(gainsDb: List<Int>) {
        gainsDb.forEachIndexed { index, db ->
            if (index < _gainsDb.value.size) setBand(index, db)
        }
    }

    /** Accepts the current preview: it becomes the state that [revert] returns to. */
    fun keep() {
        _confirmed.value = _gainsDb.value
        EqStore.save(_gainsDb.value)
    }

    /** Discards the preview and goes back to the last confirmed gains. */
    fun revert() {
        applyGains(_confirmed.value)
    }

    fun reset() {
        _gainsDb.value.indices.forEach { setBand(it, 0) }
    }

    /** Turns the system equalizer on or off without losing its settings. */
    @Synchronized
    fun setEnabled(enabled: Boolean) {
        eq?.enabled = enabled
    }

    @Synchronized
    fun release() {
        eq?.release()
        eq = null
        _gainsDb.value = emptyList()
        _centersHz.value = emptyList()
        _confirmed.value = emptyList()
    }
}
