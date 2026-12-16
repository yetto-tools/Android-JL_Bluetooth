package com.jieli.btsmart.demo.bluetooth;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.impl.JL_BluetoothManager;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.bluetooth.BluetoothCallbackImpl;
import com.jieli.bluetooth.interfaces.bluetooth.IBluetoothOperation;
import com.jieli.bluetooth.utils.BluetoothUtil;

import java.util.UUID;

/**
 * BtIODemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Bluetooth read/write data example code
 * @since 2024/12/7
 */
class BtIODemo {


    void receiveData() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        //Get the Bluetooth feature implementation object
        final IBluetoothOperation btOp = btManager.getBluetoothOperation();
        //Bluetooth event callback
        final BluetoothCallbackImpl bluetoothCallback = new BluetoothCallbackImpl() {
            @Override
            public void onBleDataNotification(BluetoothDevice device, UUID serviceUuid, UUID characteristicsUuid, byte[] data) {
                //Callback: received BLE data
            }

            @Override
            public void onSppDataNotification(BluetoothDevice device, byte[] data) {
                //Callback: received SPP data
            }
        };
        //Register the Bluetooth event callback
        btOp.registerBluetoothCallback(bluetoothCallback);
        //Unregister the Bluetooth event callback
//        btOp.unregisterBluetoothCallback(bluetoothCallback);
    }


    void sendData() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        final BluetoothDevice device = BluetoothUtil.getRemoteDevice("target device address");
        if (null == device) return;
        //data  --- data to send
        byte[] data = new byte[0];
        //Run the send-data operation
        //ret --- operation result
        boolean ret = btManager.sendDataToDevice(device, data);
    }


    void sendDataByBle() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        //Get the Bluetooth feature implementation object
        final IBluetoothOperation btOp = btManager.getBluetoothOperation();
        final BluetoothDevice device = BluetoothUtil.getRemoteDevice("target device address");
        if (null == device) return;
        //data  --- data to send
        byte[] data = new byte[0];
        //Run the send-data operation
        //ret --- operation result
        boolean ret = btOp.writeDataToBLEDevice(device, UUID.fromString("service UUID"), UUID.fromString("write characteristic UUID"), data);
    }


    void sendDataBySpp() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        //Get the Bluetooth feature implementation object
        final IBluetoothOperation btOp = btManager.getBluetoothOperation();
        final BluetoothDevice device = BluetoothUtil.getRemoteDevice("target device address");
        if (null == device) return;
        //data  --- data to send
        byte[] data = new byte[0];
        //Run the send-data operation
        //ret --- operation result
        boolean ret = btOp.writeDataToSppDevice(device, UUID.fromString("communication SPP UUID"), data);
    }
}
