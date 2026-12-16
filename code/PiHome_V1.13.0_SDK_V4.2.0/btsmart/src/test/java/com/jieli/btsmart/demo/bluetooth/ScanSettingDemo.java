package com.jieli.btsmart.demo.bluetooth;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.BleScanMessage;
import com.jieli.bluetooth.bean.BluetoothOption;
import com.jieli.bluetooth.constant.BluetoothConstant;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.utils.ParseDataUtil;

/**
 * ScanSettingDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Device search settings example code
 * @since 2024/12/9
 */
class ScanSettingDemo {

    void setNoFilterScan() {
        BluetoothOption option = BluetoothOption.createDefaultOption();
        option.setBleScanStrategy(BluetoothConstant.NONE_FILTER); //Set no filter rules
//        option.setSkipNoNameDev(false); //whether to skip devices without a name
        //Configure SDK parameters
//        Context context = null;
//        RCSPController.init(context, option);
        RCSPController.getInstance().configure(option);
    }


    void filterDeviceByOtherWay() {
        BluetoothOption option = BluetoothOption.createDefaultOption()
                .setBleScanStrategy(BluetoothConstant.NONE_FILTER) //Set no filter rules
                .setSkipNoNameDev(false); //whether to skip devices without a name
        //Configure SDK parameters
//        Context context = null;
//        RCSPController.init(context, option);
        RCSPController.getInstance().configure(option);

        //Add event listener
        RCSPController.getInstance().addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onDiscoveryStatus(boolean bBle, boolean bStart) {
                //Callback: search state
                if (!bStart) {
                    RCSPController.getInstance().removeBTRcspEventCallback(this);
                }
            }

            @Override
            public void onDiscovery(BluetoothDevice device, BleScanMessage bleScanMessage) {
                if (null == bleScanMessage) return;
                final byte[] rawData = bleScanMessage.getRawData(); //advertising data
                //TODO: implement the filter rules yourself
                //Search for JieLi devices
                BluetoothOption bluetoothOption = BluetoothOption.createDefaultOption();
                BleScanMessage message = ParseDataUtil.isFilterBleDevice(bluetoothOption, rawData);
                if(null == message){
                    //Parse other devices' data
                }
            }
        });
        //Run the BLE device scan
        RCSPController.getInstance().startBleScan(30 * 1000);
    }
}
