package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.device.music.MusicNameInfo;
import com.jieli.bluetooth.bean.device.music.MusicStatusInfo;
import com.jieli.bluetooth.bean.device.music.PlayModeInfo;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Music control test
 * @since 2021/12/2
 */
public class MusicDemo {

    public boolean isSupportDeviceMusicMode() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return false; //Device not initialized
        return deviceInfo.isDevMusicEnable();
    }

    public boolean isDeviceInDeviceMode() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return false; //Device not initialized
        return deviceInfo.getCurFunction() == AttrAndFunCode.SYS_INFO_FUNCTION_MUSIC;
    }

    void getMusicInfo() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {

            @Override
            public void onMusicNameChange(BluetoothDevice device, MusicNameInfo nameInfo) {
                //The music name info will be called back here
            }

            @Override
            public void onMusicStatusChange(BluetoothDevice device, MusicStatusInfo statusInfo) {
                //The music playback state will be called back here
            }

            @Override
            public void onPlayModeChange(BluetoothDevice device, PlayModeInfo playModeInfo) {
                //The playback mode info will be called back here
            }
        });
        //Run the get-device-music-info feature and wait for the result callback
        controller.getDeviceMusicInfo(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onMusicNameChange,
                // BTRcspEventCallback#onMusicStatusChange and BTRcspEventCallback#onPlayModeChange callbacks
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void getMusicStatus() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {

            @Override
            public void onMusicStatusChange(BluetoothDevice device, MusicStatusInfo statusInfo) {
                //The music playback state will be called back here
            }
        });
        //Run the get-device-music-playback-state feature and wait for the result callback
        controller.getDeviceMusicStatusInfo(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onMusicStatusChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void getPlayFileFormat() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {

            @Override
            public void onFileFormatChange(BluetoothDevice device, String fileFormat) {
                //The supported playback file formats will be called back here
            }
        });
        //Run the get-supported-playback-formats feature and wait for the result callback
        controller.getPlayFileFormat(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFileFormatChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void musicPlayOrPause() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the music play/pause feature and wait for the result callback
        controller.musicPlayOrPause(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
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


    void musicPlayPrev() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the play-previous-track feature and wait for the result callback
        controller.musicPlayPrev(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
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


    void musicPlayNext() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the play-next-track feature and wait for the result callback
        controller.musicPlayNext(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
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


    void musicNextPlayMode() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the switch-to-next-playback-mode feature and wait for the result callback
        controller.musicSwitchNextPlayMode(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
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


    void musicSeekToProgress(int orientation, short time) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //orientation : Constants.SEEK_ORIENTATION_FORWARD - forward, Constants.SEEK_ORIENTATION_BACK - backward
        //time : timestamp
        //Run the jump-to-timestamp feature and wait for the result callback
        controller.musicSeekToProgress(controller.getUsingDevice(), orientation, time, new OnRcspActionCallback<Boolean>() {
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
