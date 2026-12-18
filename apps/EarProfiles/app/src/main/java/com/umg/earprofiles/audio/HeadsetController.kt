package com.umg.earprofiles.audio

import android.bluetooth.BluetoothA2dp
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothProfile
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import com.umg.earprofiles.profile.Profile

/**
 * Auto-apply: when an audio device with an assigned profile connects (A2DP), that profile's
 * EQ is applied to the phone output. Uses only standard Bluetooth, no JieLi protocol.
 */
object HeadsetController {

    private const val PREFS = "headset_prefs"
    private const val KEY_ASSIGN_PREFIX = "assign_"

    private lateinit var appContext: Context
    private lateinit var findProfile: (String) -> Profile?
    private var initialized = false

    private val prefs by lazy { appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE) }

    /** Call once from the Application class. [findProfile] looks a profile up by id. */
    @Synchronized
    fun init(context: Context, findProfile: (String) -> Profile?) {
        if (initialized) return
        initialized = true
        appContext = context.applicationContext
        this.findProfile = findProfile
        appContext.registerReceiver(
            a2dpReceiver,
            IntentFilter(BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED)
        )
    }

    fun assignedProfileId(address: String): String? = prefs.getString(KEY_ASSIGN_PREFIX + address, null)

    /** Assigns [profileId] to the device with [address], or removes the assignment when null. */
    fun assign(address: String, profileId: String?) {
        prefs.edit().apply {
            if (profileId == null) remove(KEY_ASSIGN_PREFIX + address)
            else putString(KEY_ASSIGN_PREFIX + address, profileId)
        }.apply()
    }

    private val a2dpReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action != BluetoothA2dp.ACTION_CONNECTION_STATE_CHANGED) return
            if (intent.getIntExtra(BluetoothProfile.EXTRA_STATE, -1) != BluetoothProfile.STATE_CONNECTED) return
            val device = deviceFrom(intent) ?: return
            val profileId = assignedProfileId(device.address) ?: return
            val profile = findProfile(profileId) ?: return
            if (profile.phoneGainsDb.isEmpty()) return
            PhoneEqualizer.start()
            PhoneEqualizer.applyGains(profile.phoneGainsDb)
            PhoneEqualizer.keep()
            EqService.start(context)
        }
    }

    @Suppress("DEPRECATION")
    private fun deviceFrom(intent: Intent): BluetoothDevice? =
        if (Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
        else intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
}
