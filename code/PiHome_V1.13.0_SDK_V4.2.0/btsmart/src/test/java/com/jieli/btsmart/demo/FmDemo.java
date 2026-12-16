package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.device.fm.ChannelInfo;
import com.jieli.bluetooth.bean.device.fm.FmStatusInfo;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;

import java.util.List;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc FM radio test
 * @since 2021/12/2
 */
public class FmDemo {

    public boolean isSupportFMMode() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return false; //Device not initialized
        return deviceInfo.isFmEnable();
    }

    public boolean isDeviceInFMMode() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return false; //Device not initialized
        return deviceInfo.getCurFunction() == AttrAndFunCode.SYS_INFO_FUNCTION_FM;
    }

    void getFMStatus() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {

            @Override
            public void onFmStatusChange(BluetoothDevice device, FmStatusInfo fmStatusInfo) {
                //FM status info will be called back here
            }
        });
        //Run the get-FM-status-info feature and wait for the result callback
        controller.getFmInfo(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFmStatusChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void fmScanForward() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFmChannelsChange(BluetoothDevice device, List<ChannelInfo> channels) {
                //The list of discovered FM channels will be called back here
            }
        });
        //Run the search-FM-channels-forward feature and wait for the result callback
        controller.fmForwardSearchChannels(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFmChannelsChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void fmScanBackward() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFmChannelsChange(BluetoothDevice device, List<ChannelInfo> channels) {
                //The list of discovered FM channels will be called back here
            }
        });
        //Run the search-FM-channels-backward feature and wait for the result callback
        controller.fmBackwardSearchChannels(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFmChannelsChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void fmScanAllChannel() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFmChannelsChange(BluetoothDevice device, List<ChannelInfo> channels) {
                //The list of discovered FM channels will be called back here
            }
        });
        //Run the search-FM-channels feature and wait for the result callback
        controller.fmSearchAllChannels(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFmChannelsChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void fmScanStop() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the stop-FM-channel-search feature and wait for the result callback
        controller.fmStopSearch(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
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


    void fmPlayOrPause() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFmStatusChange(BluetoothDevice device, FmStatusInfo fmStatusInfo) {
                //FM status info will be called back here
            }
        });
        //Run the FM play/pause feature and wait for the result callback
        controller.fmPlayOrPause(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFmStatusChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void fmPlayPrevChannel() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFmStatusChange(BluetoothDevice device, FmStatusInfo fmStatusInfo) {
                //FM status info will be called back here
            }
        });
        //Run the play-previous-channel feature and wait for the result callback
        controller.fmPlayPrevChannel(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFmStatusChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void fmPlayNextChannel() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFmStatusChange(BluetoothDevice device, FmStatusInfo fmStatusInfo) {
                //FM status info will be called back here
            }
        });
        //Run the play-next-channel feature and wait for the result callback
        controller.fmPlayNextChannel(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFmStatusChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void fmPlayPrevFrequency() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFmStatusChange(BluetoothDevice device, FmStatusInfo fmStatusInfo) {
                //FM status info will be called back here
            }
        });
        //Run the play-previous-frequency feature and wait for the result callback
        controller.fmPlayPrevFrequency(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFmStatusChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void fmPlayNextFrequency() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFmStatusChange(BluetoothDevice device, FmStatusInfo fmStatusInfo) {
                //FM status info will be called back here
            }
        });
        //Run the play-next-frequency feature and wait for the result callback
        controller.fmPlayNextFrequency(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFmStatusChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void fmPlaySelectFreq(float freq) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFmStatusChange(BluetoothDevice device, FmStatusInfo fmStatusInfo) {
                //FM status info will be called back here
            }
        });
        //Run the play-specified-frequency feature and wait for the result callback
        controller.fmPlaySelectedFrequency(controller.getUsingDevice(), freq, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFmStatusChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    void getFmFrequency() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFrequencyTx(BluetoothDevice device, float frequency) {
                //The transmit frequency will be called back here
            }
        });
        //Run the get-transmit-frequency feature and wait for the result callback
        controller.getFmFrequency(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFrequencyTx callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }



    void setFmFrequency(float frequency) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Add the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onFrequencyTx(BluetoothDevice device, float frequency) {
                //The transmit frequency will be called back here
            }
        });
        //Run the set-specified-transmit-frequency feature and wait for the result callback
        controller.setFmFrequency(controller.getUsingDevice(), frequency, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onFrequencyTx callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

}
