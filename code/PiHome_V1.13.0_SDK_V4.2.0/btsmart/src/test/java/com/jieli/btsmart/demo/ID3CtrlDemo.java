package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.device.music.ID3MusicInfo;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;


/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc  ID3 info control test
 * @since 2021/12/2
 */
public class ID3CtrlDemo {

    public boolean isSupportBTMode() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return false; //Device not initialized
        return deviceInfo.isBtEnable();
    }

    public boolean isDeviceInBTMode() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return false; //Device not initialized
        return deviceInfo.getCurFunction() == AttrAndFunCode.SYS_INFO_FUNCTION_BT;
    }


    void controlID3Stream(boolean enable){
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onID3MusicInfo(BluetoothDevice device, ID3MusicInfo id3MusicInfo) {
                //The ID3 music info will be called back here
            }
        });
        //enable - true: on, false: off
        //Run the control-ID3-info-stream-push feature and wait for the result callback
        controller.controlAdvBroadcast(controller.getUsingDevice(), enable, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //enable = true: turns on ID3 info streaming; the ID3 info is delivered via the BTRcspEventCallback#onID3MusicInfo callback
                //enable = false: turns off ID3 info streaming
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void getID3Info(){
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onID3MusicInfo(BluetoothDevice device, ID3MusicInfo id3MusicInfo) {
                //The ID3 music info will be called back here
            }
        });
        //Run the get-all-ID3-info feature and wait for the result callback
        controller.getID3MusicInfo(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onID3MusicInfo callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void id3PlayOrPause(){
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the ID3 music play/pause feature and wait for the result callback
        controller.iD3MusicPlayOrPause(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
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


    void id3PlayPrev(){
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the ID3 music play-previous-track feature and wait for the result callback
        controller.iD3MusicPlayPrev(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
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


    void id3PlayNext(){
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the ID3 music play-next-track feature and wait for the result callback
        controller.iD3MusicPlayNext(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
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
