package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc External device test
 * @since 2021/12/2
 */
public class LineinDemo {

    public boolean isSupportAuxMode() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return false; //Device not initialized
        return deviceInfo.isAuxEnable();
    }

    public boolean isDeviceInAuxMode() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return false; //Device not initialized
        return deviceInfo.getCurFunction() == AttrAndFunCode.SYS_INFO_FUNCTION_AUX;
    }



    void getAuxStatusInfo() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onAuxStatusChange(BluetoothDevice device, boolean isPlay) {
                //External device playback state will be called back here
            }
        });
        //Run the get-external-device-playback-state feature and wait for the result callback
        controller.getAuxStatusInfo(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onAuxStatusChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void auxPlayOrPause() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the external device play/pause feature and wait for the result callback
        controller.auxPlayOrPause(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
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

}
