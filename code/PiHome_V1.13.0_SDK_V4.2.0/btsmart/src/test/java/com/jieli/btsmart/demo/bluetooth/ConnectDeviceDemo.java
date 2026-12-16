package com.jieli.btsmart.demo.bluetooth;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.constant.BluetoothConstant;
import com.jieli.bluetooth.impl.JL_BluetoothManager;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.bluetooth.BluetoothCallbackImpl;
import com.jieli.bluetooth.interfaces.bluetooth.IBluetoothOperation;
import com.jieli.bluetooth.utils.BluetoothUtil;
import com.jieli.btsmart.tool.bluetooth.BTEventCallback;

/**
 * ConnectDeviceDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Device connection example code
 * @since 2024/12/7
 */
class ConnectDeviceDemo {


    void connectDevice() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        if (btManager.getBluetoothOperation().isConnecting()) return; //Connecting to the device
        final BluetoothDevice device = BluetoothUtil.getRemoteDevice("target device address");
        if (null == device) return;
        //Bluetooth event listener
        final BTEventCallback btEventCallback = new BTEventCallback() {
            @Override
            public void onConnection(BluetoothDevice device, int status) {
                //Callback: Bluetooth connection state
            }
        };
        //Register the Bluetooth event listener
        btManager.addEventListener(btEventCallback);
        //Run connect device
        btManager.connect(device);
        //Run disconnect device
//        btManager.disconnect(device);
        //Unregister the Bluetooth event listener
//        btManager.removeEventListener(btEventCallback);
    }

    void connectBleDevice() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        if (btManager.getBluetoothOperation().isConnecting()) return; //Connecting to the device
        final BluetoothDevice device = BluetoothUtil.getRemoteDevice("target device address");
        if (null == device) return;
        //Bluetooth event listener
        final BTEventCallback btEventCallback = new BTEventCallback() {
            @Override
            public void onConnection(BluetoothDevice device, int status) {
                //Callback: Bluetooth connection state
            }
        };
        //Register the Bluetooth event listener
        btManager.addEventListener(btEventCallback);
        //Run connect the device's BLE
        btManager.connect(device, BluetoothConstant.PROTOCOL_TYPE_BLE);
        //Run disconnect BLE
//        btManager.disconnect(device);
        //Unregister the Bluetooth event listener
//        btManager.removeEventListener(btEventCallback);
    }

    void connectBleDeviceV0() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        final BluetoothDevice device = BluetoothUtil.getRemoteDevice("target device address");
        if (null == device) return;
        //Get the Bluetooth feature implementation object
        final IBluetoothOperation btOp = btManager.getBluetoothOperation();
        //Bluetooth event callback
        final BluetoothCallbackImpl bluetoothCallback = new BluetoothCallbackImpl() {
            @Override
            public void onBleConnection(BluetoothDevice device, int status) {
                //Callback: BLE device connected successfully
            }
        };
        //Register the Bluetooth event callback
        btOp.registerBluetoothCallback(bluetoothCallback);
        //Run the connect-BLE operation
        //result --- operation result
        int result = btOp.connectBLEDevice(device);
        //Run disconnect BLE
//        btOp.disconnectBLEDevice(device);
        //Unregister the Bluetooth event callback
//        btOp.unregisterBluetoothCallback(bluetoothCallback);
    }


    void connectSppDevice() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        final BluetoothDevice device = BluetoothUtil.getRemoteDevice("target device address");
        if (null == device) return;
        //Bluetooth event listener
        final BTEventCallback btEventCallback = new BTEventCallback() {
            @Override
            public void onConnection(BluetoothDevice device, int status) {
                //Callback: Bluetooth connection state
            }
        };
        //Register the Bluetooth event listener
        btManager.addEventListener(btEventCallback);
        //Run connect the device's SPP
        btManager.connect(device, BluetoothConstant.PROTOCOL_TYPE_SPP);
        //Run disconnect SPP
//        btManager.disconnect(device);
        //Unregister the Bluetooth event listener
//        btManager.removeEventListener(btEventCallback);
    }

    void connectSppDeviceV0() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        final BluetoothDevice device = BluetoothUtil.getRemoteDevice("target device address");
        if (null == device) return;
        //Get the Bluetooth feature implementation object
        final IBluetoothOperation btOp = btManager.getBluetoothOperation();
        //Bluetooth event callback
        final BluetoothCallbackImpl bluetoothCallback = new BluetoothCallbackImpl() {
            @Override
            public void onSppStatus(BluetoothDevice device, int status) {
                //Callback: SPP device connected successfully
            }
        };
        //Register the Bluetooth event callback
        btOp.registerBluetoothCallback(bluetoothCallback);
        //Run the connect-SPP operation
        //result --- operation result
        int result = btOp.connectSPPDevice(device);
        //Run disconnect SPP
//        btOp.disconnectSPPDevice(device);
        //Unregister the Bluetooth event callback
//        btOp.unregisterBluetoothCallback(bluetoothCallback);
    }


    void connectClassicDevice() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        final BluetoothDevice device = BluetoothUtil.getRemoteDevice("target device address");
        if (null == device) return;
        //Bluetooth event listener
        final BTEventCallback btEventCallback = new BTEventCallback() {
            @Override
            public void onA2dpStatus(BluetoothDevice device, int status) {
                //Callback: A2DP connection state
            }

            @Override
            public void onHfpStatus(BluetoothDevice device, int status) {
                //Callback: HFP connection state
            }
        };
        //Register the Bluetooth event listener
        btManager.addEventListener(btEventCallback);
        //Run connect the classic Bluetooth device
        btManager.startConnectByBreProfiles(device);
        //Run disconnect classic Bluetooth
//        btManager.disconnectByProfiles(device);
        //Unregister the Bluetooth event listener
//        btManager.removeEventListener(btEventCallback);
    }
}
