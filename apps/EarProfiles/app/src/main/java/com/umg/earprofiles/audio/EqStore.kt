package com.umg.earprofiles.audio

import android.content.Context

/**
 * Remembers the last confirmed phone equalizer gains, so they can be re-applied after the app
 * process is restarted (for example, when the system stops it while the service was not running).
 */
object EqStore {

    private const val PREFS = "eq_state"
    private const val KEY_GAINS = "gains"
    private const val KEY_LAYOUT = "layout"

    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    fun save(gainsDb: List<Int>) {
        if (!::appContext.isInitialized) return
        prefs().edit().putString(KEY_GAINS, gainsDb.joinToString(",")).apply()
    }

    /** The saved gains, or null when no equalizer is active. */
    fun load(): List<Int>? {
        if (!::appContext.isInitialized) return null
        return prefs().getString(KEY_GAINS, null)
            ?.split(",")
            ?.mapNotNull { it.toIntOrNull() }
            ?.takeIf { it.isNotEmpty() }
    }

    fun clear() {
        if (!::appContext.isInitialized) return
        prefs().edit().remove(KEY_GAINS).apply()
    }

    /** Saves the speaker layout name (for example "SUB"). */
    fun saveLayout(name: String) {
        if (!::appContext.isInitialized) return
        prefs().edit().putString(KEY_LAYOUT, name).apply()
    }

    fun loadLayout(): String? {
        if (!::appContext.isInitialized) return null
        return prefs().getString(KEY_LAYOUT, null)
    }

    private fun prefs() = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
