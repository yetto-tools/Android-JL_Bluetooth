package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;
import android.content.Context;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.base.CommandBase;
import com.jieli.bluetooth.bean.device.voice.VolumeInfo;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.constant.ErrorCode;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.JL_BluetoothManager;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.bluetooth.RcspCommandCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.bluetooth.utils.CommandBuilder;

import org.junit.Test;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Volume control test
 * @since 2021/12/2
 */
public class VolumeCtrlDemo {


    @Test
    public void getCurrentVolume() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onVolumeChange(BluetoothDevice device, VolumeInfo volume) {
                //The device volume info will be called back here
            }
        });
        //Run the get-current-volume feature and wait for the result callback
        controller.getCurrentVolume(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onVolumeChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void getCurrentVolumeV0(Context context) {
        //See the command-sending code in [Query device system info]
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the command --- query the current device volume
        CommandBase getCurrentVolumeCmd = CommandBuilder.buildGetSysInfoCmd(AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC,
                0x01 << AttrAndFunCode.SYS_INFO_ATTR_VOLUME);
        //Step2: run the operation command and wait for the result callback
    }

    @Test
    public void setVolume(int volume) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onVolumeChange(BluetoothDevice device, VolumeInfo volume) {
                //The device volume info will be called back here
            }
        });
        //Run the adjust-volume feature and wait for the result callback
        controller.adjustVolume(controller.getUsingDevice(), volume, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onVolumeChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void setVolumeV0(Context context, int volume) {
        //See the command-sending code in [Set device system info]
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the command --- set system volume
        CommandBase setVolumeCmd = CommandBuilder.buildSetVolumeCmd(volume);
        //Step2: run the operation command and wait for the result callback
        manager.sendCommandAsync(manager.getConnectedDevice(), setVolumeCmd, manager.getBluetoothOption().getTimeoutMs(), new RcspCommandCallback() {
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

    @Test
    public void getHighAndBassValue() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onHighAndBassChange(BluetoothDevice device, int high, int bass) {
                //The treble/bass info will be called back here
            }
        });
        //Run the get-treble/bass-info feature and wait for the result callback
        controller.getHighAndBassValue(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onHighAndBassChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void getHighAndBassValueV0(Context context) {
        //See the command-sending code in [Query device system info]
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the command --- query treble/bass settings
        CommandBase getHighAndBassCmd = CommandBuilder.buildGetSysInfoCmd(AttrAndFunCode.SYS_INFO_FUNCTION_PUBLIC,
                0x01 << AttrAndFunCode.SYS_INFO_ATTR_HIGH_AND_BASS);
        //Step2: run the operation command and wait for the result callback
    }

    @Test
    public void setHighAndBassValue(int high, int bass) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onHighAndBassChange(BluetoothDevice device, int high, int bass) {
                //The treble/bass info will be called back here
            }
        });
        //Run the set-treble/bass feature and wait for the result callback
        controller.setHighAndBassValue(controller.getUsingDevice(), high, bass, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onHighAndBassChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void setHighAndBassValueV0(Context context, int high, int bass) {
        //See the command-sending code in [Set device system info]
        //Step0: get the JL_BluetoothManager object
        JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Step1: build the command --- set treble/bass settings
        CommandBase setHighAndBassCmd = CommandBuilder.buildSetHighAndBassCmd(high, bass);
        //Step2: run the operation command and wait for the result callback
    }

}
