package com.jieli.btsmart.tool.bluetooth;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.BleScanMessage;
import com.jieli.bluetooth.bean.VoiceData;
import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.base.CommandBase;
import com.jieli.bluetooth.bean.base.VoiceMode;
import com.jieli.bluetooth.bean.history.HistoryBluetoothDevice;
import com.jieli.bluetooth.interfaces.bluetooth.IBluetoothEventListener;
import com.jieli.btsmart.data.model.bluetooth.AlarmBean;
import com.jieli.btsmart.data.model.bluetooth.AlarmListInfo;
import com.jieli.btsmart.data.model.bluetooth.BatteryInfo;
import com.jieli.btsmart.data.model.bluetooth.ChannelInfo;
import com.jieli.btsmart.data.model.bluetooth.DefaultAlarmBell;
import com.jieli.btsmart.data.model.bluetooth.DevStorageInfo;
import com.jieli.btsmart.data.model.bluetooth.EqInfo;
import com.jieli.btsmart.data.model.bluetooth.EqPresetInfo;
import com.jieli.btsmart.data.model.bluetooth.FileFormatInfo;
import com.jieli.btsmart.data.model.bluetooth.FmStatusInfo;
import com.jieli.btsmart.data.model.bluetooth.ID3MusicInfo;
import com.jieli.btsmart.data.model.bluetooth.LightControlInfo;
import com.jieli.btsmart.data.model.bluetooth.MusicNameInfo;
import com.jieli.btsmart.data.model.bluetooth.MusicStatusInfo;
import com.jieli.btsmart.data.model.bluetooth.PlayModeInfo;
import com.jieli.btsmart.data.model.bluetooth.VolumeInfo;

import java.util.List;

/**
 * Abstract Bluetooth event callback class
 *
 * @author zqjasonZhong
 * @version V1.0
 * @since 2020/5/13
 */
@SuppressWarnings("EmptyMethod")
public abstract class BTEventCallback implements IBluetoothEventListener {

    @Override
    public void onAdapterStatus(boolean bEnabled, boolean bHasBle) {

    }

    @Override
    public void onDiscoveryStatus(boolean bBle, boolean bStart) {

    }

    @Override
    public void onDiscovery(BluetoothDevice device) {

    }

    @Override
    public void onDiscovery(BluetoothDevice device, BleScanMessage bleScanMessage) {

    }

    @Override
    public void onShowDialog(BluetoothDevice device, BleScanMessage bleScanMessage) {

    }

    @Override
    public void onBondStatus(BluetoothDevice device, int status) {

    }

    @Override
    public void onConnection(BluetoothDevice device, int status) {

    }

    @Override
    public void onSwitchConnectedDevice(BluetoothDevice device) {

    }

    @Override
    public void onA2dpStatus(BluetoothDevice device, int status) {

    }

    @Override
    public void onHfpStatus(BluetoothDevice device, int status) {

    }

    @Override
    public void onSppStatus(BluetoothDevice device, int status) {

    }

    @Override
    public void onDeviceCommand(BluetoothDevice device, CommandBase cmd) {

    }

    @Override
    public void onDeviceData(BluetoothDevice device, byte[] data) {

    }

    @Override
    public void onDeviceVoiceData(BluetoothDevice device, byte[] data) {

    }

    @Override
    public void onDeviceVoiceData(BluetoothDevice device, VoiceData data) {

    }

    @Override
    public void onDeviceVadEnd(BluetoothDevice device) {

    }

    @Override
    public void onError(BaseError error) {

    }

    @Override
    public void onDeviceResponse(BluetoothDevice device, CommandBase response) {

    }

    /* =====================================================================================
     * Callbacks to add later
     * ===================================================================================== */

    /**
     * Device mode changed callback
     *
     * @param mode current device mode
     */
    public void onDeviceModeChange(int mode) {

    }

    /**
     * Device system volume changed callback
     *
     * @param volume device system volume
     */
    public void onVolumeChange(VolumeInfo volume) {

    }

    /**
     * Device EQ info changed callback
     *
     * @param eqInfo EQ info
     */
    public void onEqChange(EqInfo eqInfo) {

    }

    /**
     * Device external storage changed callback
     *
     * @param storageInfo device info
     */
    public void onDevStorageInfoChange(DevStorageInfo storageInfo) {

    }

    /**
     * Device supported file formats callback
     *
     * @param fileFormatInfo supported file formats of the device
     */
    public void onFileFormatChange(FileFormatInfo fileFormatInfo) {

    }

    /**
     * Music track changed callback
     *
     * @param nameInfo music info
     */
    public void onMusicNameChange(MusicNameInfo nameInfo) {

    }

    /**
     * Music playback state callback
     *
     * @param statusInfo music state
     */
    public void onMusicStatusChange(MusicStatusInfo statusInfo) {

    }

    /**
     * Playback mode changed callback
     *
     * @param playModeInfo playback mode info
     */
    public void onPlayModeChange(PlayModeInfo playModeInfo) {

    }

    /**
     * Device battery level changed callback
     *
     * @param batteryInfo battery info
     */
    public void onBatteryChange(BatteryInfo batteryInfo) {

    }

    /**
     * External device state callback
     *
     * @param isPlay whether playing
     */
    public void onAuxStatusChange(boolean isPlay) {

    }

    /**
     * Forced upgrade callback
     */
    @Deprecated
    public void onMandatoryUpgrade() {

    }

    /**
     * Forced upgrade callback
     *
     * @param device device that needs a forced upgrade
     */
    public void onMandatoryUpgrade(BluetoothDevice device){

    }

    /**
     * FM channel changed callback
     *
     * @param channels channel info list
     */
    public void onFmChannelsChange(List<ChannelInfo> channels) {

    }

    /**
     * FM status info changed callback
     *
     * @param fmStatusInfo FM status info
     */
    public void onFmStatusChange(FmStatusInfo fmStatusInfo) {

    }

    /**
     * Alarm list updated callback
     *
     * @param alarmListInfo alarm list
     */
    public void onAlarmListChange(AlarmListInfo alarmListInfo) {

    }
    /**
     * Default alarm ringtone list
     *
     * @param bells default alarm ringtone list
     */

    public void onAlarmDefaultBellListChange(List<DefaultAlarmBell> bells) {

    }


    /**
     * Current alarm info callback
     *
     * @param alarmListInfo alarm info
     */
    @Deprecated
    public void onAlarmNotify(AlarmListInfo alarmListInfo) {

    }

    /**
     * Current alarm info callback
     *
     * @param alarmBean alarm info
     */
    public void onAlarmNotify(AlarmBean alarmBean) {

    }

    /**
     * Alarm stopped callback
     */
    public void onAlarmStop() {

    }

    /**
     * Channel transmission callback
     *
     * @param frequency frequency channel
     */
    public void onFrequencyTx(float frequency) {

    }

    /**
     * Peripheral mode changed callback
     *
     * @param mode peripheral mode
     */
    public void onPeripheralsModeChange(int mode) {

    }

    /**
     * Peripheral connection state changed callback
     *
     * @param connect whether connected
     * @param mac     device MAC address
     */
    public void onPeripheralsConnectStatusChange(boolean connect, String mac) {

    }

    /**
     * Delete connection record succeeded callback
     *
     * @param device connection record
     */
    public void onRemoveHistoryDeviceSuccess(HistoryBluetoothDevice device) {

    }

    /**
     * Delete connection record failed callback
     *
     * @param error failure reason
     */
    public void onRemoveHistoryDeviceFailed(BaseError error) {

    }

    /**
     * ID3 song info callback
     *
     * @param id3MusicInfo ID3 song info
     */
    public void onID3MusicInfo(ID3MusicInfo id3MusicInfo) {

    }

    /**
     * Treble/bass changed callback
     *
     * @param high treble
     * @param bass bass
     */
    public void onHighAndBassChange(int high, int bass) {
    }

    /**
     * EQ preset value changed
     *
     * @param eqPresetInfo preset value
     */
    public void onEqPresetChange(EqPresetInfo eqPresetInfo) {

    }

    public void onPhoneCallStatusChange(int status) {

    }

    public void onFixedLenData(int type, byte[] data) {

    }

    public void onLightControlInfo(LightControlInfo lightControlInfo) {

    }

    /**
     * TWS connection state callback
     *
     * @param device Bluetooth device
     * @param isTwsConnected whether TWS is connected
     */
    public void onTwsStatusChange(BluetoothDevice device, boolean isTwsConnected){

    }

    public void onSoundCardEqChange(EqInfo eqInfo) {
    }


    public void onSoundCardStatusChange(long mask, byte[] values) {
    }

    /**
     * External Flash fault callback
     *
     * @param device device object
     */
    public void onExternalFlashSysException(BluetoothDevice device, int state){

    }

    /**
     * Current noise-processing mode info
     *
     * @param device device in use
     * @param voiceMode noise-processing mode
     */
    public void onCurrentVoiceMode(BluetoothDevice device, VoiceMode voiceMode){

    }

    /**
     * All noise-processing mode info of the device
     *
     * @param device device in use
     * @param voiceModes list of noise-processing mode info
     */
    public void onVoiceModeList(BluetoothDevice device, List<VoiceMode> voiceModes){

    }

}
