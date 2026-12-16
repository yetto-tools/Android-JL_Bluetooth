package com.jieli.btsmart.demo.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothProfile;
import android.content.Context;

import androidx.annotation.NonNull;

import com.jieli.bluetooth.bean.BluetoothOption;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.JL_BluetoothManager;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.impl.rcsp.RcspOpImpl;
import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.demo.bluetooth.ble.BleManager;
import com.jieli.btsmart.demo.bluetooth.ble.interfaces.BleEventCallback;

import java.util.UUID;

/**
 * initDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Initialization example
 * @since 2024/12/4
 */
public class initDemo {

    /**
     * Initialize using the SDK's built-in Bluetooth implementation
     *
     * @param context Context context
     */
    public void initByJLBtManager(Context context) {
        if (null == context || RCSPController.isInit()) return; //Already initialized
        BluetoothOption option = BluetoothOption.createDefaultOption()
                .setUseMultiDevice(true)
                .setUseDeviceAuth(true)
                .setPriority(BluetoothOption.PREFER_BLE);
        //Initialize and configure the Bluetooth library
        //RCSPController's default implementation is JL_BluetoothManager
        RCSPController.init(context, option);

        //RCSP library core operations class
        RcspOpImpl rcspOp = RCSPController.getInstance().getRcspOp();
        //SDK built-in Bluetooth operations class
        JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
    }

    /**
     * Initialize by implementing the Bluetooth proxy yourself
     *
     * @param context Context context
     */
    public void initByCustomBluetoothManager(Context context) {
        if (null == context || RCSPController.isInit()) return; //Already initialized
        BluetoothOption option = BluetoothOption.createDefaultOption()
                .setUseMultiDevice(true)
                .setUseDeviceAuth(true)
                .setPriority(BluetoothOption.PREFER_BLE);
        //Initialize and configure the Bluetooth library
        //You can manage the Bluetooth implementation yourself
        RCSPController.init(new CustomBluetoothManager(context, option));

        //RCSP library core operations class
        RcspOpImpl rcspOp = RCSPController.getInstance().getRcspOp();
    }


    /**
     * Custom Bluetooth manager
     */
    private static final class CustomBluetoothManager extends RcspOpImpl {

        //BLE service UUID
        private final static UUID UUID_SERVICE = BleManager.BLE_UUID_SERVICE;
        //BLE write characteristic UUID
        private final static UUID UUID_WRITE = BleManager.BLE_UUID_WRITE;
        //BLE notification characteristic UUID
        private final static UUID UUID_NOTIFICATION = BleManager.BLE_UUID_NOTIFICATION;

        /**
         * Third-party Bluetooth library implementation
         */
        //FIXME: replace with the custom Bluetooth library implementation
        private final BleManager bleManager = BleManager.getInstance();


        public CustomBluetoothManager(@NonNull Context context, @NonNull BluetoothOption option) {
            super(context, option);
            bleManager.registerBleEventCallback(mBleEventCallback);
        }

        @Override
        public boolean isDeviceConnected(BluetoothDevice device) {
            //FIXME: need to return whether the device is connected
            return bleManager.isConnectedDevice(device);
        }

        @Override
        public boolean sendDataToDevice(BluetoothDevice device, byte[] data) {
            //FIXME: the Bluetooth data-send feature needs to be implemented.
            //FIXME: 1. When sending data over BLE, watch out for MTU packet splitting and queued sending
            //FIXME: 2. This implementation can be blocking or asynchronous
            if (!isDeviceConnected(device)) {
                return false;
            }
            bleManager.writeDataByBleAsync(device, UUID_SERVICE, UUID_WRITE, data,
                    (device1, serviceUUID, characteristicUUID, result, data1) -> {
                        JL_Log.d(TAG, "sendDataToDevice", "send : " + result);
                    });
            return true;
        }

        public boolean connect(BluetoothDevice device) {
            return bleManager.connectBleDevice(device);
        }

        public void disconnect(BluetoothDevice device) {
            bleManager.disconnectBleDevice(device);
        }

        @Override
        public void release() {
            super.release();
            bleManager.unregisterBleEventCallback(mBleEventCallback);
        }

        private final BleEventCallback mBleEventCallback = new BleEventCallback() {
            @Override
            public void onBleConnection(BluetoothDevice device, int status) {
                super.onBleConnection(device, status);
                //Convert the connection state
                int btState = StateCode.CONNECTION_DISCONNECT;
                switch (status) {
                    case BluetoothProfile.STATE_CONNECTED:
                        btState = StateCode.CONNECTION_OK;
                        break;
                    case BluetoothProfile.STATE_CONNECTING:
                        btState = StateCode.CONNECTION_CONNECTING;
                        break;
                }
                JL_Log.d(TAG, "onBleConnection", "device : " + device + ", status : " + status + ", convert state : " + btState);
                //TODO: pass through the device connection state; avoid passing in duplicate states for the same device
                notifyBtDeviceConnection(device, btState);
            }

            @Override
            public void onBleDataNotification(BluetoothDevice device, UUID serviceUuid, UUID characteristicsUuid, byte[] data) {
                super.onBleDataNotification(device, serviceUuid, characteristicsUuid, data);
                if (device != null && UUID_SERVICE.equals(serviceUuid) && UUID_NOTIFICATION.equals(characteristicsUuid)) {
                    //TODO: pass through the received data
                    notifyReceiveDeviceData(device, data);
                }
            }
        };
    }
}
