package com.jieli.btsmart.demo.bluetooth;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.BleScanMessage;
import com.jieli.bluetooth.constant.BluetoothConstant;
import com.jieli.bluetooth.impl.JL_BluetoothManager;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.btsmart.tool.bluetooth.BTEventCallback;

/**
 * ScanDeviceDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Device scan example code
 * @since 2024/12/7
 */
class ScanDeviceDemo {

    void scanDevice() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        //Bluetooth event listener
        final BTEventCallback btEventCallback = new BTEventCallback() {
            @Override
            public void onDiscoveryStatus(boolean bBle, boolean bStart) {
                //Callback: device discovery state
            }

            @Override
            public void onDiscovery(BluetoothDevice device, BleScanMessage bleScanMessage) {
                //Callback: discovered device
            }
        };
        //Register the Bluetooth event listener
        btManager.addEventListener(btEventCallback);
        int scanType = BluetoothConstant.SCAN_TYPE_BLE; //scan device type --- BLE device
        // BluetoothConstant.SCAN_TYPE_CLASSIC --- classic Bluetooth device
        int timeout = 30 * 1000; //scan timeout --- 30 seconds
        //Run the device scan
        btManager.scan(scanType, timeout);
        //Unregister the Bluetooth event listener
//        btManager.removeEventListener(btEventCallback);
    }

    void stopScan() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        //Run stop device scan
        btManager.stopScan();
    }

}
