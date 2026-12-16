package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;
import android.content.Context;

import com.jieli.bluetooth.bean.BleScanMessage;
import com.jieli.bluetooth.bean.base.AttrBean;
import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.base.CommandBase;
import com.jieli.bluetooth.bean.command.double_connect.QueryPhoneBtInfoCmd;
import com.jieli.bluetooth.bean.command.tws.GetADVInfoCmd;
import com.jieli.bluetooth.bean.device.DevBroadcastMsg;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.device.double_connect.ConnectedBtInfo;
import com.jieli.bluetooth.bean.device.double_connect.DeviceBtInfo;
import com.jieli.bluetooth.bean.device.double_connect.DoubleConnectionState;
import com.jieli.bluetooth.bean.history.HistoryBluetoothDevice;
import com.jieli.bluetooth.bean.response.ADVInfoResponse;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.constant.Constants;
import com.jieli.bluetooth.constant.ErrorCode;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.JL_BluetoothManager;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.bluetooth.RcspCommandCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.bluetooth.utils.CommandBuilder;
import com.jieli.btsmart.MainApplication;
import com.jieli.btsmart.constant.SConstant;
import com.jieli.btsmart.tool.configure.DoubleConnectionSp;
import com.jieli.btsmart.util.AppUtil;
import com.jieli.btsmart.util.UIHelper;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc TWS feature test
 * @since 2021/12/2
 */
public class TwsDemo {


    public void getTwsInfo(int mask) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //mask = 0xffffffff; //get all attributes
        //Run the get-device-settings-info feature and wait for the result callback
        controller.getDeviceSettingsInfo(controller.getUsingDevice(), mask, new OnRcspActionCallback<ADVInfoResponse>() {
            @Override
            public void onSuccess(BluetoothDevice device, ADVInfoResponse message) {
                //Success callback
                //message - settings info
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void getTwsInfoV0(Context context, int mask) {
        //Get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Build the feature command
        //mask = 0xffffffff;  -- get all attributes
        CommandBase getTwsInfoCmd = CommandBuilder.buildGetADVInfoCmd(mask);
        //Run the get-device-settings-info feature and wait for the result callback
        manager.sendCommandAsync(manager.getConnectedDevice(), getTwsInfoCmd, manager.getBluetoothOption().getTimeoutMs(), new RcspCommandCallback() {
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) {
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                //Success callback
                //Get the corresponding command data
                GetADVInfoCmd command = (GetADVInfoCmd) cmd;
                //Get the reply data
                //Note: for a command with no reply data, the reply data is null
                boolean isHasResponse = command.getType() == CommandBase.FLAG_HAVE_PARAMETER_AND_RESPONSE
                        || command.getType() == CommandBase.FLAG_NO_PARAMETER_AND_RESPONSE;
                if (isHasResponse) {
                    ADVInfoResponse response = command.getResponse();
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


    public void controlADVBroadcast(boolean enable) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onDeviceBroadcast(BluetoothDevice device, DevBroadcastMsg broadcast) {
                //The device advertising info will be called back here
            }
        });
        //enable - on/off
        //Run the control-device-advertising-info feature and wait for the result callback
        controller.controlAdvBroadcast(controller.getUsingDevice(), enable, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //enable = true: turns on device advertising info; the data is delivered via the BTRcspEventCallback#onDeviceBroadcast callback
                //enable = false: turns off device advertising info
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void configFunctionSettings(int type, byte[] value) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //type - type
        //value - data
        //Run the set-device-feature and wait for the result callback
        controller.modifyDeviceSettingsInfo(controller.getUsingDevice(), type, value, new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Success callback
                //message - result code; 0 means success, anything else is an error code
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void requestDeviceOperation() {
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {

            @Override
            public void onTwsStatusChange(BluetoothDevice device, boolean isTwsConnected) {
                //The TWS connection state will be called back here
            }

            @Override
            public void onDeviceRequestOp(BluetoothDevice device, int op) {
                //The device request operation will be called back here
                switch (op) {
                    case Constants.ADV_REQUEST_OP_UPDATE_CONFIGURE: //Actively update the config info
//                        controller.getDeviceSettingsInfo(device, 0xffffffff, null);
                        break;
                    case Constants.ADV_REQUEST_OP_UPDATE_AFTER_REBOOT://Updating the config info takes effect after a restart
//                        controller.getDeviceSettingsInfo(device, 0xffffffff, new OnRcspActionCallback<ADVInfoResponse>() {
//                            @Override
//                            public void onSuccess(BluetoothDevice device, ADVInfoResponse message) {
//                                controller.rebootDevice(device, null);
//                            }
//
//                            @Override
//                            public void onError(BluetoothDevice device, BaseError error) {
//
//                            }
//                        });
                        break;
                    case Constants.ADV_REQUEST_OP_SYNC_TIME: //Request to sync the connection time
//                        int connectedTime = (int) (Calendar.getInstance().getTimeInMillis() / 1000);
//                        controller.updateConnectedTime(device, connectedTime, null);
                        break;
                    case Constants.ADV_REQUEST_OP_RECONNECT_DEVICE://Request to reconnect the device
                        break;
                    case Constants.ADV_REQUEST_OP_SYNC_DEVICE_INFO: //Request to sync device info
//                        controller.requestDeviceInfo(device, 0xffffffff, null);
                        break;
                }
            }
        });
    }


    public void updateConnectedTime() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        int connectedTime = (int) (Calendar.getInstance().getTimeInMillis() / 1000); //Access time
        //Run the sync-access-time feature and wait for the result callback
        controller.updateConnectedTime(controller.getUsingDevice(), connectedTime, new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Success callback
                //message - result code; 0 means success, anything else is an error code
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void configDeviceName(String name) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the set-device-name feature and wait for the result callback
        controller.configDeviceName(controller.getUsingDevice(), name, new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Success callback
                //message - result code; 0 means success, anything else is an error code
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void configKeySettings(List<ADVInfoResponse.KeySettings> keySettingsList) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the set-key-effect feature and wait for the result callback
        controller.configKeySettings(controller.getUsingDevice(), keySettingsList, new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Success callback
                //message - result code; 0 means success, anything else is an error code
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void configLedSettings(List<ADVInfoResponse.LedSettings> ledSettingsList) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the set-blink-effect feature and wait for the result callback
        controller.configLedSettings(controller.getUsingDevice(), ledSettingsList, new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Success callback
                //message - result code; 0 means success, anything else is an error code
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void updateFunctionValue(int type, byte value) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //type - specified feature
        //value - value
        //Run the update-value-of-specified-feature feature and wait for the result callback
        controller.updateFunctionValue(controller.getUsingDevice(), type, value, new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Success callback
                //message - result code; 0 means success, anything else is an error code
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public boolean checkBleScanMsgIsNeck(BleScanMessage bleScanMessage) {
        /** Whether the device type is an earphone type (0x02, 0x03):
         0x00 -- speaker type
         0x01 -- charging case type
         0x02 -- TWS earbud type
         0x03 -- earphone type
         0x04 -- sound card type
         0x05 -- watch type */
        boolean isHeadset = UIHelper.isHeadsetByDeviceType(bleScanMessage.getDeviceType());
        //Whether the advertising packet version is the neck-band version
        boolean isNeck = isHeadset && bleScanMessage.getVersion() == SConstant.ADV_INFO_VERSION_NECK_HEADSET;
        return isNeck;
    }


    public boolean checkHistoryDeviceIsNeck(HistoryBluetoothDevice history) {
        /** Whether the chip type is an earphone type (2, 4):
         0: AI SDK (692X_AI smart
         speaker SDK)
         1: ST SDK (692X_standard
         speaker SDK)
         2:693x_TWS SDK
         3:695xSDK
         4:697x_TWS SDK
         5:696x_soundbox
         6:696x_tws
         7:695x_sound_card
         8:695x_sound_watch
         9:701x_sound_watch */
        boolean isHeadsetType = history != null && UIHelper.isHeadsetType(history.getChipType());
        boolean isNeck = isHeadsetType && history.getAdvVersion() != SConstant.ADV_INFO_VERSION_NECK_HEADSET;//Advertising packet type is not neck-band
        return isNeck;
    }

    public void isSupportDoubleConnection() {
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Check whether dual-connection is supported
        final BluetoothDevice device = controller.getUsingDevice();
        boolean isSupportDoubleConnection = controller.isSupportDoubleConnection(device);
    }

    public void isSupportDoubleConnectionV0(Context context) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: get device info
        final BluetoothDevice device = manager.getConnectedDevice();
        DeviceInfo deviceInfo = manager.getDeviceInfo(device);
        //Step2: check whether dual-connection is supported
        boolean isSupportDoubleConnection = deviceInfo != null && deviceInfo.isSupportDoubleConnection();
    }

    public void getDoubleConnectionState() {
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onDoubleConnectionChange(BluetoothDevice device, DoubleConnectionState state) {
                //Callback: dual-connection state
            }
        });
        //Run the query-dual-connection-state feature and wait for the result callback
        final BluetoothDevice device = controller.getUsingDevice();
        controller.queryDoubleConnectionState(device, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The info is delivered via the BTRcspEventCallback#onDoubleConnectionChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void getDoubleConnectionStateV0(Context context) {
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the command --- query the dual-connection state
        CommandBase getDoubleConnectionStateCmd = CommandBuilder.buildGetSysInfoCmd(AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC,
                0x00000001 << AttrAndFunCode.SYS_INFO_ATTR_DOUBLE_CONNECT);

    }


    public void setDoubleConnectionState() {
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onDoubleConnectionChange(BluetoothDevice device, DoubleConnectionState state) {
                //Callback: dual-connection state
            }
        });
        //Run the set-dual-connection-state feature and wait for the result callback
        final BluetoothDevice device = controller.getUsingDevice();
        final DoubleConnectionState state = controller.getDeviceInfo(device).getDoubleConnectionState();
        state.setOn(true);//Set on/off
        controller.setDoubleConnectionState(device, state, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //You can wait for the device to push the info, or query it actively
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void setDoubleConnectionStateV0(Context context) {
        //Step0: get the JL_BluetoothManager object
        final JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        final BluetoothDevice device = manager.getConnectedDevice();
        //Call the [Get dual-connection state] feature first; afterwards it can be read from the cache
        final DoubleConnectionState state = manager.getDeviceInfo(device).getDoubleConnectionState();
        state.setOn(true);//Set on/off
        //Build the set-dual-connection-state command
        List<AttrBean> list = new ArrayList<>();
        AttrBean attrBean = new AttrBean();
        attrBean.setType(AttrAndFunCode.SYS_INFO_ATTR_DOUBLE_CONNECT);
        attrBean.setAttrData(state.toData());
        list.add(attrBean);
        CommandBase setDoubleConnectionStateCmd = CommandBuilder.buildSetSysInfoCmd(AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC, list);
    }

    public void queryConnectedPhoneBtInfo() {
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onConnectedBtInfo(BluetoothDevice device, ConnectedBtInfo info) {
                //Callback: phone info of connected devices
            }
        });
        //Run the query-phone-info-of-connected-devices feature and wait for the result callback
        final BluetoothDevice device = controller.getUsingDevice();
        //Query the local info saved in the database
        DeviceBtInfo deviceBtInfo = DoubleConnectionSp.getInstance().getDeviceBtInfo(device.getAddress());
        if (null == deviceBtInfo) {
            String btName = AppUtil.getBtName(MainApplication.getApplication());
            deviceBtInfo = new DeviceBtInfo().setBtName(btName);
        }
        controller.queryConnectedPhoneBtInfo(device, deviceBtInfo, new OnRcspActionCallback<ConnectedBtInfo>() {
            @Override
            public void onSuccess(BluetoothDevice device, ConnectedBtInfo message) {
                //Success callback
                //The info is delivered via the BTRcspEventCallback#onConnectedBtInfo callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void queryConnectedPhoneBtInfoV0(Context context) {
        //Step0: get the JL_BluetoothManager object
        final JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: get the device currently in use
        final BluetoothDevice device = manager.getConnectedDevice();
        if (null == device) return;
        //Step2: run the query-phone-info-of-connected-devices feature and wait for the result callback
        DeviceBtInfo deviceBtInfo = DoubleConnectionSp.getInstance().getDeviceBtInfo(device.getAddress());
        if (null == deviceBtInfo) {
            String btName = AppUtil.getBtName(MainApplication.getApplication());
            deviceBtInfo = new DeviceBtInfo().setBtName(btName);
        }
        CommandBase queryConnectedPhoneBtInfoCmd = CommandBuilder.buildQueryConnectedPhoneBtInfoCmd(deviceBtInfo);
        manager.sendRcspCommand(device, queryConnectedPhoneBtInfoCmd, new RcspCommandCallback() {
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Step3: check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Abnormal device state; handle the exception
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                QueryPhoneBtInfoCmd queryPhoneBtInfoCmd = (QueryPhoneBtInfoCmd) cmd;
                QueryPhoneBtInfoCmd.Response resp = queryPhoneBtInfoCmd.getResponse();
                if(null == resp){
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_DATA_FORMAT, "Device reply is error."));
                    return;
                }
                //Parse the data
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }
}
