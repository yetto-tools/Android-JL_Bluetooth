package com.umg.earprofiles.bt

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.content.Context
import com.jieli.bluetooth.bean.BleScanMessage
import com.jieli.bluetooth.bean.BluetoothOption
import com.jieli.bluetooth.bean.base.BaseError
import com.jieli.bluetooth.bean.base.VoiceMode
import com.jieli.bluetooth.bean.device.eq.EqInfo
import com.jieli.bluetooth.bean.device.voice.VolumeInfo
import com.jieli.bluetooth.impl.rcsp.RCSPController
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback
import com.umg.earprofiles.profile.Profile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Current volume and the maximum supported by the earphones. */
data class VolumeState(val current: Int = 0, val max: Int = 0)

/**
 * Thin wrapper over the JieLi RCSP SDK ([RCSPController]).
 * Exposes the device state as flows and sends commands to the connected earphones.
 */
object EarController {

    private const val SCAN_TIMEOUT_MS = 10_000

    private val _devices = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    val devices: StateFlow<List<BluetoothDevice>> = _devices.asStateFlow()

    private val _connected = MutableStateFlow<BluetoothDevice?>(null)
    val connected: StateFlow<BluetoothDevice?> = _connected.asStateFlow()

    private val _volume = MutableStateFlow(VolumeState())
    val volume: StateFlow<VolumeState> = _volume.asStateFlow()

    private val _voiceModes = MutableStateFlow<List<VoiceMode>>(emptyList())
    val voiceModes: StateFlow<List<VoiceMode>> = _voiceModes.asStateFlow()

    private val _currentVoiceMode = MutableStateFlow(VoiceMode.VOICE_MODE_CLOSE)
    val currentVoiceMode: StateFlow<Int> = _currentVoiceMode.asStateFlow()

    private val _eq = MutableStateFlow<EqInfo?>(null)
    val eq: StateFlow<EqInfo?> = _eq.asStateFlow()

    private val _lastError = MutableStateFlow<String?>(null)
    val lastError: StateFlow<String?> = _lastError.asStateFlow()

    private var initialized = false

    private val rcspCallback = object : BTRcspEventCallback() {
        override fun onDiscovery(device: BluetoothDevice?, scanMessage: BleScanMessage?) {
            val dev = device ?: return
            val current = _devices.value
            if (current.none { it.address == dev.address }) {
                _devices.value = current + dev
            }
        }

        override fun onConnection(device: BluetoothDevice?, status: Int) {
            refreshConnected()
        }

        override fun onVolumeChange(device: BluetoothDevice?, volume: VolumeInfo?) {
            volume ?: return
            _volume.value = VolumeState(volume.volume, volume.maxVol)
        }

        override fun onVoiceModeList(device: BluetoothDevice?, voiceModes: MutableList<VoiceMode>?) {
            _voiceModes.value = voiceModes?.toList() ?: emptyList()
        }

        override fun onCurrentVoiceMode(device: BluetoothDevice?, voiceMode: VoiceMode?) {
            voiceMode ?: return
            _currentVoiceMode.value = voiceMode.mode
        }

        override fun onEqChange(device: BluetoothDevice?, eqInfo: EqInfo?) {
            _eq.value = eqInfo
        }
    }

    /** Must be called once from the Application class. Safe to call again. */
    @Synchronized
    fun init(context: Context) {
        if (initialized) return
        if (!RCSPController.isInit()) {
            val option = BluetoothOption.createDefaultOption()
                .setPriority(BluetoothOption.PREFER_BLE)
                .setUseMultiDevice(false)
                .setMtu(509)
                .setBleScanMode(2)
            RCSPController.init(context.applicationContext, option)
        }
        RCSPController.getInstance().addBTRcspEventCallback(rcspCallback)
        initialized = true
    }

    // ---- connection -------------------------------------------------------

    fun startScan() {
        _devices.value = emptyList()
        if (!RCSPController.getInstance().startBleScan(SCAN_TIMEOUT_MS)) {
            _lastError.value = "Could not start the Bluetooth scan"
        }
    }

    fun stopScan() {
        RCSPController.getInstance().stopScan()
    }

    fun connect(device: BluetoothDevice) {
        stopScan()
        RCSPController.getInstance().connectDevice(device)
    }

    fun disconnect() {
        val dev = connected.value ?: return
        RCSPController.getInstance().disconnectDevice(dev)
    }

    private fun refreshConnected() {
        val rcsp = RCSPController.getInstance()
        val using = rcsp.usingDevice
        _connected.value = if (using != null && rcsp.isDeviceConnected(using)) using else null
        if (_connected.value != null) refreshAll()
    }

    // ---- device state -----------------------------------------------------

    /** Reads volume, ANC modes and EQ from the connected earphones. */
    fun refreshAll() {
        val dev = currentDevice() ?: return
        val rcsp = RCSPController.getInstance()
        rcsp.getCurrentVolume(dev, requestCallback("read volume"))
        rcsp.getAllVoiceModes(dev, requestCallback("read noise modes"))
        rcsp.getCurrentVoiceMode(dev, requestCallback("read current noise mode"))
        rcsp.getEqInfo(dev, requestCallback("read EQ"))
    }

    // ---- commands ---------------------------------------------------------

    fun setVolume(value: Int) {
        val dev = currentDevice() ?: return
        RCSPController.getInstance().adjustVolume(dev, value, requestCallback("set volume"))
    }

    fun setNoiseMode(mode: Int) {
        val dev = currentDevice() ?: return
        val voiceMode = _voiceModes.value.firstOrNull { it.mode == mode }
        if (voiceMode == null) {
            _lastError.value = "This device does not offer noise mode $mode"
            return
        }
        RCSPController.getInstance().setCurrentVoiceMode(dev, voiceMode, requestCallback("set noise mode"))
    }

    /** Applies the EQ gains (dB per band) with the given EQ mode. */
    fun setEq(mode: Int, gains: List<Int>, freqs: List<Int>) {
        val dev = currentDevice() ?: return
        val bytes = ByteArray(gains.size) { gains[it].toByte() }
        val eq = EqInfo(mode, bytes, freqs.toIntArray())
        RCSPController.getInstance().configEqInfo(dev, eq, requestCallback("set EQ"))
    }

    /** Applies every setting stored in a profile to the connected earphones. */
    fun applyProfile(profile: Profile) {
        setVolume(profile.volume)
        setNoiseMode(profile.noiseMode)
        setEq(profile.eqMode, profile.eqGains, profile.eqFreqs)
    }

    fun clearError() {
        _lastError.value = null
    }

    @SuppressLint("MissingPermission")
    fun deviceName(device: BluetoothDevice): String =
        try {
            device.name ?: device.address
        } catch (e: SecurityException) {
            device.address
        }

    private fun currentDevice(): BluetoothDevice? {
        val dev = connected.value
        if (dev == null) _lastError.value = "Connect to the earphones first"
        return dev
    }

    private fun requestCallback(action: String) = object : OnRcspActionCallback<Boolean> {
        override fun onSuccess(device: BluetoothDevice?, result: Boolean?) {}

        override fun onError(device: BluetoothDevice?, error: BaseError?) {
            _lastError.value = "Failed to $action: ${error?.message ?: "unknown error"}"
        }
    }
}
