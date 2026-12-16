package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;
import android.content.Context;

import com.jieli.bluetooth.bean.base.AttrBean;
import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.base.CommandBase;
import com.jieli.bluetooth.bean.base.CommonResponse;
import com.jieli.bluetooth.bean.base.VoiceMode;
import com.jieli.bluetooth.bean.command.GetSysInfoCmd;
import com.jieli.bluetooth.bean.command.GetTargetInfoCmd;
import com.jieli.bluetooth.bean.command.UpdateSysInfoCmd;
import com.jieli.bluetooth.bean.command.data.DataCmd;
import com.jieli.bluetooth.bean.command.data.DataHasResponseCmd;
import com.jieli.bluetooth.bean.command.tws.RequestAdvOpCmd;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.device.alarm.AlarmBean;
import com.jieli.bluetooth.bean.device.alarm.AlarmListInfo;
import com.jieli.bluetooth.bean.device.alarm.DefaultAlarmBell;
import com.jieli.bluetooth.bean.device.double_connect.ConnectedBtInfo;
import com.jieli.bluetooth.bean.device.double_connect.DoubleConnectionState;
import com.jieli.bluetooth.bean.device.eq.DynamicLimiterParam;
import com.jieli.bluetooth.bean.device.eq.EqInfo;
import com.jieli.bluetooth.bean.device.eq.EqPresetInfo;
import com.jieli.bluetooth.bean.device.eq.ReverberationParam;
import com.jieli.bluetooth.bean.device.fm.ChannelInfo;
import com.jieli.bluetooth.bean.device.fm.FmStatusInfo;
import com.jieli.bluetooth.bean.device.hearing.HearingAssistInfo;
import com.jieli.bluetooth.bean.device.hearing.HearingChannelsStatus;
import com.jieli.bluetooth.bean.device.light.LightControlInfo;
import com.jieli.bluetooth.bean.device.music.ID3MusicInfo;
import com.jieli.bluetooth.bean.device.music.MusicNameInfo;
import com.jieli.bluetooth.bean.device.music.MusicStatusInfo;
import com.jieli.bluetooth.bean.device.music.PlayModeInfo;
import com.jieli.bluetooth.bean.device.status.BatteryInfo;
import com.jieli.bluetooth.bean.device.status.DevStorageInfo;
import com.jieli.bluetooth.bean.device.voice.VoiceFunc;
import com.jieli.bluetooth.bean.device.voice.VolumeInfo;
import com.jieli.bluetooth.bean.parameter.DataParam;
import com.jieli.bluetooth.bean.parameter.RequestAdvOpParam;
import com.jieli.bluetooth.bean.parameter.SearchDevParam;
import com.jieli.bluetooth.bean.parameter.UpdateSysInfoParam;
import com.jieli.bluetooth.bean.response.SysInfoResponse;
import com.jieli.bluetooth.bean.response.TargetInfoResponse;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.constant.Command;
import com.jieli.bluetooth.constant.Constants;
import com.jieli.bluetooth.constant.ErrorCode;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.JL_BluetoothManager;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.bluetooth.RcspCommandCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.bluetooth.utils.CommandBuilder;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Bluetooth control library test
 * @since 2021/12/2
 */
public class BtRcspControlDemo {


    public void getDeviceInfo() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the request-device feature and wait for the result callback
        controller.requestDeviceInfo(controller.getUsingDevice(), 0xffffffff, new OnRcspActionCallback<DeviceInfo>() {
            @Override
            public void onSuccess(BluetoothDevice device, DeviceInfo message) {
                //Success callback
                //message - device info
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
        //Second way: get the cached device info
        DeviceInfo deviceInfo = controller.getDeviceInfo();
    }


    public void getDeviceInfoV0(Context context, int mask) {
        //Get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Build the feature command
        //mask = 0xffffffff;  -- get all attributes
        CommandBase getDeviceInfoCmd = CommandBuilder.buildGetDeviceInfoCmd(mask);
        //Run the get-device-info feature and wait for the result callback
        manager.sendCommandAsync(manager.getConnectedDevice(), getDeviceInfoCmd, manager.getBluetoothOption().getTimeoutMs(), new RcspCommandCallback() {
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Abnormal device state; handle the exception
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                //Success callback
                //Get the corresponding command data
                GetTargetInfoCmd command = (GetTargetInfoCmd) cmd;
                //Get the reply data
                //Note: for a command with no reply data, the reply data is null
                boolean isHasResponse = command.getType() == CommandBase.FLAG_HAVE_PARAMETER_AND_RESPONSE
                        || command.getType() == CommandBase.FLAG_NO_PARAMETER_AND_RESPONSE;
                if (isHasResponse) {
                    TargetInfoResponse response = command.getResponse();
                    if (null == response) {
                        onErrCode(device, new BaseError(ErrorCode.SUB_ERR_DATA_FORMAT, "Response data is error."));
                        return;
                    }
                    //Process the device's reply data
                }
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void getSysInfo() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {

            @Override
            public void onDevStorageInfoChange(BluetoothDevice device, DevStorageInfo storageInfo) {
                //The device storage info will be called back here
            }

            @Override
            public void onDeviceModeChange(BluetoothDevice device, int mode) {
                //The device mode will be called back here
            }
        });
        int func = AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC; //Common attributes
        //Query the current device mode and device storage info
        int mask = 0x01 << AttrAndFunCode.SYS_INFO_ATTR_CUR_MODE_TYPE | 0x01 << AttrAndFunCode.SYS_INFO_ATTR_MUSIC_DEV_STATUS;
        //Run the query-device-system-info feature and wait for the result callback
        controller.getDevSysInfo(controller.getUsingDevice(), func, mask, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onDeviceModeChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void getSysInfoV0(Context context) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the query-device-system-info command
        //Function code
        int function = AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC; //Common attributes
        //Query the current device mode and device storage info
        int mask = 0x01 << AttrAndFunCode.SYS_INFO_ATTR_CUR_MODE_TYPE | 0x01 << AttrAndFunCode.SYS_INFO_ATTR_MUSIC_DEV_STATUS;
        CommandBase getSysInfoCmd = CommandBuilder.buildGetSysInfoCmd((byte) function, mask);
        //Step2: run the operation command and wait for the result callback
        manager.sendCommandAsync(manager.getConnectedDevice(), getSysInfoCmd, manager.getBluetoothOption().getTimeoutMs(), new RcspCommandCallback() {
            //Callback: reply command
            //Note: when there is no reply, the command itself is returned
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Step3: check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Abnormal device state; handle the exception
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                //Success callback
                //Step4: check whether there is reply data
                //Note: for a command with no reply data, the reply data is null
                boolean isHasResponse = cmd.getType() == CommandBase.FLAG_HAVE_PARAMETER_AND_RESPONSE
                        || cmd.getType() == CommandBase.FLAG_NO_PARAMETER_AND_RESPONSE;
                if (isHasResponse) {
                    //Step5: get the corresponding command data
                    GetSysInfoCmd command = (GetSysInfoCmd) cmd;
                    //Step6: get the reply data
                    SysInfoResponse response = command.getResponse();
                    if (null == response) { //Reply data is empty, which means the device's reply is faulty; handle the exception
                        onErrCode(device, new BaseError(ErrorCode.SUB_ERR_DATA_FORMAT, "Response data is error."));
                        return;
                    }
                    //Process the device's reply data
                    //response.getFunction(); //Function code
                    //response.getAttrs();    //Function attributes
                }
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void getDeviceModeInfo() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onDeviceModeChange(BluetoothDevice device, int mode) {
                //Callback: device mode
            }
        });
        //Run the get-device-mode-info feature and wait for the result callback
        controller.getCurrentDevModeInfo(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onDeviceModeChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void getDeviceModeInfoV0(Context context) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the query-device-system-info command
        CommandBase getCurrentModeCmd = CommandBuilder.buildGetSysInfoCmd(AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC,
                0x01 << AttrAndFunCode.SYS_INFO_ATTR_CUR_MODE_TYPE);
        //Step2: run the operation command and wait for the result callback
        manager.sendCommandAsync(manager.getConnectedDevice(), getCurrentModeCmd, manager.getBluetoothOption().getTimeoutMs(), new RcspCommandCallback() {
            //Callback: reply command
            //Note: when there is no reply, the command itself is returned
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Step3: check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Abnormal device state; handle the exception
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                //Success callback
                //Step4: check whether there is reply data
                //Note: for a command with no reply data, the reply data is null
                boolean isHasResponse = cmd.getType() == CommandBase.FLAG_HAVE_PARAMETER_AND_RESPONSE
                        || cmd.getType() == CommandBase.FLAG_NO_PARAMETER_AND_RESPONSE;
                if (isHasResponse) {
                    //Step5: get the corresponding command data
                    GetSysInfoCmd command = (GetSysInfoCmd) cmd;
                    //Step6: get the reply data
                    SysInfoResponse response = command.getResponse();
                    if (null == response) { //Reply data is empty, which means the device's reply is faulty; handle the exception
                        onErrCode(device, new BaseError(ErrorCode.SUB_ERR_DATA_FORMAT, "Response data is error."));
                        return;
                    }
                    //Process the device's reply data
                    //response.getFunction(); //Function code
                    //response.getAttrs();    //Function attributes
                }
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void getDevStorageInfo() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onDevStorageInfoChange(BluetoothDevice device, DevStorageInfo storageInfo) {
                //Callback: device storage info
            }
        });
        //Run the get-device-storage-info feature and wait for the result callback
        controller.getDevStorageInfo(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onDevStorageInfoChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void setSysInfo() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        int fun = AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC; //Common attributes
        //Set device volume - 14
        AttrBean attrBean = new AttrBean();
        attrBean.setType(AttrAndFunCode.SYS_INFO_ATTR_VOLUME);
        attrBean.setAttrData(new byte[]{(byte) 0x0E});
        List<AttrBean> data = new ArrayList<>();
        data.add(attrBean);
        //Run the set-device-system-property feature and wait for the result callback
        controller.setDevSysInfo(controller.getUsingDevice(), fun, data, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void setSysInfoV0(Context context) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the set-device-system-property command
        //Function code
        int function = AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC; //Common attributes
        //Data list
        AttrBean attrBean = new AttrBean();
        attrBean.setType(AttrAndFunCode.SYS_INFO_ATTR_VOLUME);  //System volume
        attrBean.setAttrData(new byte[]{(byte) 0x0E}); //Level 14
        List<AttrBean> data = new ArrayList<>();
        data.add(attrBean);
        CommandBase setSysInfoCmd = CommandBuilder.buildSetSysInfoCmd((byte) function, data);
        //Step2: run the operation command and wait for the result callback
        manager.sendCommandAsync(manager.getConnectedDevice(), setSysInfoCmd, manager.getBluetoothOption().getTimeoutMs(), new RcspCommandCallback() {
            //Callback: reply command
            //Note: when there is no reply, the command itself is returned
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Step3: check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Abnormal device state; handle the exception
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                //Success callback
                //After the system adjustment succeeds, notify via the update-device-system-info command
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void receiveSysInfo() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Define the Bluetooth RCSP event listener
        final BTRcspEventCallback callback = new BTRcspEventCallback() {
            @Override
            public void onDeviceModeChange(BluetoothDevice device, int mode) {
                //Callback: device mode
            }

            @Override
            public void onVolumeChange(BluetoothDevice device, VolumeInfo volume) {
                //Callback: device volume info
            }

            @Override
            public void onEqChange(BluetoothDevice device, EqInfo eqInfo) {
                //Callback: equalizer adjustment parameters
            }

            @Override
            public void onDevStorageInfoChange(BluetoothDevice device, DevStorageInfo storageInfo) {
                //Callback: device storage info
            }

            @Override
            public void onFileFormatChange(BluetoothDevice device, String fileFormat) {
                //Callback: supported playback formats
            }

            @Override
            public void onMusicNameChange(BluetoothDevice device, MusicNameInfo nameInfo) {
                //Callback: music name info
            }

            @Override
            public void onMusicStatusChange(BluetoothDevice device, MusicStatusInfo statusInfo) {
                //Callback: music state info
            }

            @Override
            public void onPlayModeChange(BluetoothDevice device, PlayModeInfo playModeInfo) {
                //Callback: playback mode info
            }

            @Override
            public void onAuxStatusChange(BluetoothDevice device, boolean isPlay) {
                //Callback: external device playback state
            }

            @Override
            public void onFmChannelsChange(BluetoothDevice device, List<ChannelInfo> channels) {
                //Callback: FM channel list info
            }

            @Override
            public void onFmStatusChange(BluetoothDevice device, FmStatusInfo fmStatusInfo) {
                //Callback: FM status info
            }

            @Override
            public void onAlarmListChange(BluetoothDevice device, AlarmListInfo alarmListInfo) {
                //Callback: alarm list info
            }

            @Override
            public void onAlarmDefaultBellListChange(BluetoothDevice device, List<DefaultAlarmBell> bells) {
                //Callback: alarm default ringtone list
            }

            @Override
            public void onAlarmNotify(BluetoothDevice device, AlarmBean alarmBean) {
                //Callback: alarm reminder
            }

            @Override
            public void onAlarmStop(BluetoothDevice device, AlarmBean alarmBean) {
                //Callback: alarm stopped
            }

            @Override
            public void onID3MusicInfo(BluetoothDevice device, ID3MusicInfo id3MusicInfo) {
                //Callback: ID3 music info
            }

            @Override
            public void onHighAndBassChange(BluetoothDevice device, int high, int bass) {
                //Callback: treble/bass info
            }

            @Override
            public void onEqPresetChange(BluetoothDevice device, EqPresetInfo eqPresetInfo) {
                //Callback: equalizer preset info
            }

            @Override
            public void onPhoneCallStatusChange(BluetoothDevice device, int status) {
                //Callback: phone call state
            }

            @Override
            public void onExpandFunction(BluetoothDevice device, int type, byte[] data) {
                //Callback: extended function info
            }

            @Override
            public void onLightControlInfo(BluetoothDevice device, LightControlInfo lightControlInfo) {
                //Callback: light control info
            }

            @Override
            public void onSoundCardEqChange(BluetoothDevice device, EqInfo eqInfo) {
                //Callback: sound card info
            }

            @Override
            public void onSoundCardStatusChange(BluetoothDevice device, long mask, byte[] values) {
                //Callback: sound card state info
            }

            @Override
            public void onCurrentVoiceMode(BluetoothDevice device, VoiceMode voiceMode) {
                //Callback: current noise-processing mode info
            }

            @Override
            public void onVoiceModeList(BluetoothDevice device, List<VoiceMode> voiceModes) {
                //Callback: noise-processing list info
            }

            @Override
            public void onSearchDevice(BluetoothDevice device, SearchDevParam searchDevParam) {
                //Callback: find-device parameters
            }

            @Override
            public void onReverberation(BluetoothDevice device, ReverberationParam param) {
                //Callback: reverberation parameters
            }

            @Override
            public void onDynamicLimiter(BluetoothDevice device, DynamicLimiterParam param) {
                //Callback: dynamic limiter parameters
            }

            @Override
            public void onBatteryChange(BluetoothDevice device, BatteryInfo batteryInfo) {
                //Callback: battery info
            }

            @Override
            public void onHearingAssistInfo(BluetoothDevice device, HearingAssistInfo hearingAssistInfo) {
                //Callback: assistive-listening info
            }

            @Override
            public void onHearingChannelsStatus(BluetoothDevice device, HearingChannelsStatus hearingChannelsStatus) {
                //Callback: assistive-listening channel state
            }

            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                //Callback: sound effect feature changed
            }

            @Override
            public void onDoubleConnectionChange(BluetoothDevice device, DoubleConnectionState state) {
                //Callback: dual-connection state
            }

            @Override
            public void onConnectedBtInfo(BluetoothDevice device, ConnectedBtInfo info) {
                //Callback: info of connected devices
            }
        };
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(callback);
        //Remove the Bluetooth RCSP event listener
        //TODO: Each time an event listener is added, it must be removed once it is no longer needed, to avoid receiving duplicate callbacks.
//        controller.removeBTRcspEventCallback(callback);
    }


    public void receiveSysInfoV0(Context context) {
        //Get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Define the Bluetooth RCSP event listener
        final BTRcspEventCallback callback = new BTRcspEventCallback() {
            @Override
            public void onDeviceModeChange(BluetoothDevice device, int mode) {
                //Callback: device mode
            }

            @Override
            public void onVolumeChange(BluetoothDevice device, VolumeInfo volume) {
                //Callback: device volume info
            }

            @Override
            public void onEqChange(BluetoothDevice device, EqInfo eqInfo) {
                //Callback: equalizer adjustment parameters
            }

            @Override
            public void onDevStorageInfoChange(BluetoothDevice device, DevStorageInfo storageInfo) {
                //Callback: device storage info
            }

            @Override
            public void onFileFormatChange(BluetoothDevice device, String fileFormat) {
                //Callback: supported playback formats
            }

            @Override
            public void onMusicNameChange(BluetoothDevice device, MusicNameInfo nameInfo) {
                //Callback: music name info
            }

            @Override
            public void onMusicStatusChange(BluetoothDevice device, MusicStatusInfo statusInfo) {
                //Callback: music state info
            }

            @Override
            public void onPlayModeChange(BluetoothDevice device, PlayModeInfo playModeInfo) {
                //Callback: playback mode info
            }

            @Override
            public void onAuxStatusChange(BluetoothDevice device, boolean isPlay) {
                //Callback: external device playback state
            }

            @Override
            public void onFmChannelsChange(BluetoothDevice device, List<ChannelInfo> channels) {
                //Callback: FM channel list info
            }

            @Override
            public void onFmStatusChange(BluetoothDevice device, FmStatusInfo fmStatusInfo) {
                //Callback: FM status info
            }

            @Override
            public void onAlarmListChange(BluetoothDevice device, AlarmListInfo alarmListInfo) {
                //Callback: alarm list info
            }

            @Override
            public void onAlarmDefaultBellListChange(BluetoothDevice device, List<DefaultAlarmBell> bells) {
                //Callback: alarm default ringtone list
            }

            @Override
            public void onAlarmNotify(BluetoothDevice device, AlarmBean alarmBean) {
                //Callback: alarm reminder
            }

            @Override
            public void onAlarmStop(BluetoothDevice device, AlarmBean alarmBean) {
                //Callback: alarm stopped
            }

            @Override
            public void onID3MusicInfo(BluetoothDevice device, ID3MusicInfo id3MusicInfo) {
                //Callback: ID3 music info
            }

            @Override
            public void onHighAndBassChange(BluetoothDevice device, int high, int bass) {
                //Callback: treble/bass info
            }

            @Override
            public void onEqPresetChange(BluetoothDevice device, EqPresetInfo eqPresetInfo) {
                //Callback: equalizer preset info
            }

            @Override
            public void onPhoneCallStatusChange(BluetoothDevice device, int status) {
                //Callback: phone call state
            }

            @Override
            public void onExpandFunction(BluetoothDevice device, int type, byte[] data) {
                //Callback: extended function info
            }

            @Override
            public void onLightControlInfo(BluetoothDevice device, LightControlInfo lightControlInfo) {
                //Callback: light control info
            }

            @Override
            public void onSoundCardEqChange(BluetoothDevice device, EqInfo eqInfo) {
                //Callback: sound card info
            }

            @Override
            public void onSoundCardStatusChange(BluetoothDevice device, long mask, byte[] values) {
                //Callback: sound card state info
            }

            @Override
            public void onCurrentVoiceMode(BluetoothDevice device, VoiceMode voiceMode) {
                //Callback: current noise-processing mode info
            }

            @Override
            public void onVoiceModeList(BluetoothDevice device, List<VoiceMode> voiceModes) {
                //Callback: noise-processing list info
            }

            @Override
            public void onSearchDevice(BluetoothDevice device, SearchDevParam searchDevParam) {
                //Callback: find-device parameters
            }

            @Override
            public void onReverberation(BluetoothDevice device, ReverberationParam param) {
                //Callback: reverberation parameters
            }

            @Override
            public void onDynamicLimiter(BluetoothDevice device, DynamicLimiterParam param) {
                //Callback: dynamic limiter parameters
            }

            @Override
            public void onBatteryChange(BluetoothDevice device, BatteryInfo batteryInfo) {
                //Callback: battery info
            }

            @Override
            public void onHearingAssistInfo(BluetoothDevice device, HearingAssistInfo hearingAssistInfo) {
                //Callback: assistive-listening info
            }

            @Override
            public void onHearingChannelsStatus(BluetoothDevice device, HearingChannelsStatus hearingChannelsStatus) {
                //Callback: assistive-listening channel state
            }

            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                //Callback: sound effect feature changed
            }

            @Override
            public void onDoubleConnectionChange(BluetoothDevice device, DoubleConnectionState state) {
                //Callback: dual-connection state
            }

            @Override
            public void onConnectedBtInfo(BluetoothDevice device, ConnectedBtInfo info) {
                //Callback: info of connected devices
            }
        };
        //Add the Bluetooth RCSP event listener
        manager.addEventListener(callback);
        //Remove the Bluetooth RCSP event listener
        //TODO: Each time an event listener is added, it must be removed once it is no longer needed, to avoid receiving duplicate callbacks.
//        manager.removeEventListener(callback);
    }


    public void switchDeviceMode(byte mode) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onDeviceModeChange(BluetoothDevice device, int mode) {
                //Callback: device mode
            }
        });
        //byte SYS_INFO_FUNCTION_BT :  0 //Bluetooth mode
        //byte SYS_INFO_FUNCTION_MUSIC : 1 //Music mode
        //byte SYS_INFO_FUNCTION_RTC : 2   //clock mode
        //byte SYS_INFO_FUNCTION_AUX : 3   //Linein mode
        //byte SYS_INFO_FUNCTION_FM  : 4   //FM mode
        //byte SYS_INFO_FUNCTION_LIGHT : 5 //Light mode
        //Run the switch-device-mode feature and wait for the result callback
        controller.switchDeviceMode(controller.getUsingDevice(), mode, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onDeviceModeChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void switchDeviceModeV0(Context context) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the command
        byte mode = AttrAndFunCode.SYS_INFO_FUNCTION_BT;   //-- Bluetooth mode
//                    AttrAndFunCode.SYS_INFO_FUNCTION_MUSIC -- device music mode
//                    AttrAndFunCode.SYS_INFO_FUNCTION_RTC   -- clock mode (alarm, stopwatch)
//                    AttrAndFunCode.SYS_INFO_FUNCTION_AUX   -- external input control mode
//                    AttrAndFunCode.SYS_INFO_FUNCTION_FM    -- FM control mode
//                    AttrAndFunCode.SYS_INFO_FUNCTION_LIGHT -- light mode
        CommandBase switchDevModeCmd = CommandBuilder.buildSwitchModeCmd(mode);
        //Step2: run the operation command and wait for the result callback
        manager.sendCommandAsync(manager.getConnectedDevice(), switchDevModeCmd, manager.getBluetoothOption().getTimeoutMs(), new RcspCommandCallback() {
            //Callback: reply command
            //Note: when there is no reply, the command itself is returned
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Step3: check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Abnormal device state; handle the exception
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                //Success callback
                //After the system adjustment succeeds, notify via the update-device-system-info command
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void rebootDevice() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the restart-device feature and wait for the result callback
        controller.rebootDevice(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void rebootDeviceV0(Context context) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the restart command
        CommandBase rebootCmd = CommandBuilder.buildRebootCmd();
        //Step2: send the restart command and wait for the result callback
        manager.sendCommandAsync(manager.getConnectedDevice(), rebootCmd, manager.getBluetoothOption().getTimeoutMs(), new RcspCommandCallback() {
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Step3: check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Abnormal device state; handle the exception
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                //Success callback
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void receiveCommandAndResponse(Context context) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: add the Bluetooth RCSP event callback
        manager.addEventListener(new BTRcspEventCallback() {
            //Callback: command sent by the device
            @Override
            public void onDeviceCommand(BluetoothDevice device, CommandBase cmd) {
                super.onDeviceCommand(device, cmd);
                //Step2: process the command
                if (cmd.getId() != Command.CMD_ADV_DEV_REQUEST_OPERATION) {
                    //Filter the command
                    return;
                }
                //Step3: check whether a reply command is needed
                //Commands that need a reply: send the result back after processing
                //Commands that do not need a reply are complete after processing
                boolean isHasResponse = cmd.getType() == CommandBase.FLAG_HAVE_PARAMETER_AND_RESPONSE
                        || cmd.getType() == CommandBase.FLAG_NO_PARAMETER_AND_RESPONSE;
                //Only handle the target command - request operation
                RequestAdvOpCmd requestAdvOpCmd = (RequestAdvOpCmd) cmd;
                //Step4: get the parameters
                RequestAdvOpParam param = requestAdvOpCmd.getParam();
                if (null == param) return; //Exception handling
                //Step5: process the data
                switch (param.getOp()) {
                    case Constants.ADV_REQUEST_OP_UPDATE_CONFIGURE: //Update the config
                        break;
                    case Constants.ADV_REQUEST_OP_SYNC_TIME: //Sync the time
                        break;
                }
                //Step6. Reply with the result
                if (isHasResponse) {
                    //Assemble the result
                    requestAdvOpCmd.setStatus(StateCode.STATUS_SUCCESS);
                    //Assemble the parameters
                    requestAdvOpCmd.setParam(null);
                    //Send the reply command
                    manager.sendCommandResponse(device, requestAdvOpCmd);
                }
            }
        });
    }


    public void sendDataHandle(Context context, int responseOpId, byte[] data) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the feature command (e.g., build the command packet)
        DataParam param = new DataParam(data);   //Set the data
        param.setXmOpCode(responseOpId);         //Set the response command number
        CommandBase dataCmd = new DataCmd(param);
        //By default the data packet has no reply; set this if a reply is needed
//        dataCmd = new DataHasResponseCmd(param);
        //Step2: run the operation command and wait for the result callback
        manager.sendCommandAsync(manager.getConnectedDevice(), dataCmd, manager.getBluetoothOption().getTimeoutMs(), new RcspCommandCallback() {
            //Callback: reply command
            //Note: when there is no reply, the command itself is returned
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Step3: check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Abnormal device state; handle the exception
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                //Success callback
                //Step4: check whether there is reply data
                //Note: for a command with no reply data, the reply data is null
                boolean isHasResponse = cmd.getType() == CommandBase.FLAG_HAVE_PARAMETER_AND_RESPONSE
                        || cmd.getType() == CommandBase.FLAG_NO_PARAMETER_AND_RESPONSE;
                if (isHasResponse) {
                    //Step5: get the corresponding command data
                    DataHasResponseCmd dataCmd = (DataHasResponseCmd) cmd;
                    //Step6: get the reply data
                    CommonResponse response = dataCmd.getResponse();
                    if (null == response) { //Reply data is empty, which means the device's reply is faulty; handle the exception
                        onErrCode(device, new BaseError(ErrorCode.SUB_ERR_DATA_FORMAT, "Response data is error."));
                        return;
                    }
                    //Process the device's reply data
                    int responseOpID = dataCmd.getParam().getXmOpCode();
                    byte[] data = response.getRawData();
                    //parseData(data);
                }
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }



    public void receiveSysInfo(Context context) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: add the Bluetooth RCSP event callback
        manager.addEventListener(new BTRcspEventCallback() {
            //Callback: command sent by the device
            @Override
            public void onDeviceCommand(BluetoothDevice device, CommandBase cmd) {
                super.onDeviceCommand(device, cmd);
                //Step2: process the command
                if (cmd.getId() != Command.CMD_SYS_INFO_AUTO_UPDATE) {
                    //Filter the command
                    return;
                }
                //Only handle the target command - notify device system info
                UpdateSysInfoCmd updateSysInfoCmd = (UpdateSysInfoCmd) cmd;
                //Step4: get the parameters
                UpdateSysInfoParam param = updateSysInfoCmd.getParam();
                if (null == param) return; //Exception handling
                //Step5: process the data
//                param.getFunction();  //Function code
//                param.getParamData(); //Function attributes
            }
        });
    }


    public void setFunction(Context context) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the set-feature command
        //Function code
        int function = AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC; //Common attributes
        //Flag
        int flag = 0;
        // Extended parameters
        byte[] extend = null;
        CommandBase setFunctionCmd = CommandBuilder.buildFunctionCmd((byte) function, (byte) flag, extend);
        //Step2: run the operation command and wait for the result callback
        manager.sendCommandAsync(manager.getConnectedDevice(), setFunctionCmd, manager.getBluetoothOption().getTimeoutMs(), new RcspCommandCallback() {
            //Callback: reply command
            //Note: when there is no reply, the command itself is returned
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Step3: check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Abnormal device state; handle the exception
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                //Success callback
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void buildCmd() {
        CommandBase getCurrentModeCmd = CommandBuilder.buildGetSysInfoCmd(AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC,
                0x01 << AttrAndFunCode.SYS_INFO_ATTR_CUR_MODE_TYPE);
        byte mode = AttrAndFunCode.SYS_INFO_FUNCTION_BT;   //-- Bluetooth mode
//                    AttrAndFunCode.SYS_INFO_FUNCTION_MUSIC -- device music mode
//                    AttrAndFunCode.SYS_INFO_FUNCTION_RTC   -- clock mode (alarm, stopwatch)
//                    AttrAndFunCode.SYS_INFO_FUNCTION_AUX   -- external input control mode
//                    AttrAndFunCode.SYS_INFO_FUNCTION_FM    -- FM control mode
//                    AttrAndFunCode.SYS_INFO_FUNCTION_LIGHT -- light mode
        CommandBase switchDevModeCmd = CommandBuilder.buildSwitchModeCmd(mode);
        CommandBase getMusicDevStatusCmd = CommandBuilder.buildGetSysInfoCmd(AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC,
                0x01 << AttrAndFunCode.SYS_INFO_ATTR_MUSIC_DEV_STATUS);
    }

}
