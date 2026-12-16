package com.jieli.btsmart.demo.bluetooth;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.os.Handler;
import android.os.Looper;

import com.jieli.bluetooth.bean.ble.BleCharacteristic;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.bluetooth.BluetoothCallbackImpl;

import java.util.List;
import java.util.UUID;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Custom UUID usage example
 * <p>
 * Use case: the customer wants to use other UUIDs, in addition to the RCSP UUID, to transfer custom protocol data
 * </p>
 * @since 2022/12/30
 */
public class CustomUuidDemo {
    private final String TAG = CustomUuidDemo.class.getSimpleName();
    private final RCSPController mController = RCSPController.getInstance(); //Initialize the RCSPController object

    private final UUID serverUUID = UUID.fromString("custom service UUID");
    private final UUID writeCharacteristicUUID = UUID.fromString("custom write characteristic UUID");
    private final UUID notifyCharacteristicUUID = UUID.fromString("custom notify characteristic UUID");

    private boolean isEnableOk;   //Whether enabling the custom notification succeeded

    private static final int DEFAULT_TIMEOUT = 6000;

    private static final int MSG_DISCOVERY_SERVER = 0x01;
    private static final int MSG_ENABLE_CUSTOM_UUID = 0x02;
    private final Handler mUIHandler = new Handler(Looper.getMainLooper(), msg -> {
        switch (msg.what) {
            case MSG_DISCOVERY_SERVER: {
                //Service discovery timed out; handle it as a failed service discovery
                if (msg.obj instanceof BluetoothGatt) {
                    BluetoothGatt gatt = (BluetoothGatt) msg.obj;
                    //TODO: callback for abnormal device connection
//                    gatt.disconnect(); //can be used to detect an abnormal BLE link
                }
                break;
            }
            case MSG_ENABLE_CUSTOM_UUID: {
                //Enabling the UUID timed out; handle it as an enable failure
                if (msg.obj instanceof BluetoothGatt) {
                    BluetoothGatt gatt = (BluetoothGatt) msg.obj;
                    //TODO: handle the case where enabling the UUID failed
                }
                break;
            }
        }
        return true;
    });


    public void init() {
        //Can be set in the RCSPController configuration, or reconfigured before connecting the device
//        mController.getBtOperation().getBluetoothOption().setUseDeviceAuth(false); //whether to enable device authentication, depending on project requirements
        mController.getBtOperation().registerBluetoothCallback(bluetoothCallback);   //Register the Bluetooth event listener callback to enable the custom UUID
    }


    public boolean sendCustomData(byte[] data) {
        if (!mController.isDeviceConnected()) { //Device not connected
            return false;
        }
        //TODO: depending on the case: if the device must reply with data, wait for the enable to succeed; otherwise it is not needed
        if (!isEnableOk) { //Enable not yet successful
            return false;
        }
        boolean ret = mController.getBtOperation().writeDataToBLEDevice(getConnectedDevice(), serverUUID, writeCharacteristicUUID, data);
        System.out.println("sendCustomData >>> " + ret);
        return ret;
    }


    public void release() {
        isEnableOk = false;
        //Disconnect device
        mController.getBtOperation().disconnectBtDevice(getConnectedDevice());
        //Unregister callback
        mController.getBtOperation().unregisterBluetoothCallback(bluetoothCallback);
        //If RCSPController is not needed, it can also be released
//        mController.destroy();
        mUIHandler.removeCallbacksAndMessages(null);
    }

    private BluetoothDevice getConnectedDevice() {
        return mController.getUsingDevice();
    }

    private final BluetoothCallbackImpl bluetoothCallback = new BluetoothCallbackImpl() {
        @Override
        public void onConnection(BluetoothDevice device, int status) {
            isEnableOk = false;
            if (status == StateCode.CONNECTION_OK) {
                //Device connected successfully
                DeviceInfo deviceInfo = mController.getDeviceInfo(device);
                if (!deviceInfo.isMandatoryUpgrade()) { //Device does not need a forced upgrade; normal mode
                    if (mController.getBtOperation().isConnectedGattDevice(device)) { //BLE connection succeeded
                        //Enable the custom notification characteristic UUID
                        BluetoothGatt gatt = mController.getBtOperation().getDeviceGatt(device);
                        List<BluetoothGattService> services = gatt.getServices();
                        if (services != null && !services.isEmpty()) {
                            onBleServiceDiscovery(device, BluetoothGatt.GATT_SUCCESS, services);
                        } else {
                            if (!gatt.discoverServices()) {
                                //TODO: service discovery failed; consider retrying after a delay
                            } else {
                                mUIHandler.removeMessages(MSG_DISCOVERY_SERVER);
                                mUIHandler.sendMessageDelayed(mUIHandler.obtainMessage(MSG_DISCOVERY_SERVER, gatt), DEFAULT_TIMEOUT);
                            }
                        }
                        return;
                    }
                }
                //TODO: the device connected state can be called back here
            }
        }

        @Override
        public void onBleServiceDiscovery(BluetoothDevice device, int status, List<BluetoothGattService> services) {
            mUIHandler.removeMessages(MSG_DISCOVERY_SERVER);
            if (status != BluetoothGatt.GATT_SUCCESS || services == null) return;
            for (BluetoothGattService service : services) {
                if (serverUUID.equals(service.getUuid())) { //Found the custom Server UUID
                    BluetoothGattCharacteristic characteristic = service.getCharacteristic(notifyCharacteristicUUID);
                    if (characteristic != null) { //Found the custom notification characteristic UUID
                        BluetoothGatt gatt = mController.getBtOperation().getDeviceGatt(device);
                        BleCharacteristic bleCharacteristic = new BleCharacteristic(serverUUID, notifyCharacteristicUUID,
                                BluetoothGattCharacteristic.PROPERTY_NOTIFY);
                        boolean ret = mController.getBtOperation().enableBLEDeviceNotification(gatt, bleCharacteristic);
                        System.out.printf("开始使能[%s]的操作结果:%s\n", notifyCharacteristicUUID, ret);
                        if (!ret) {
                            //TODO: handle enable failure
                        } else {
                            //Start an enable-UUID callback timeout task
                            mUIHandler.removeMessages(MSG_ENABLE_CUSTOM_UUID);
                            mUIHandler.sendMessageDelayed(mUIHandler.obtainMessage(MSG_ENABLE_CUSTOM_UUID, gatt), DEFAULT_TIMEOUT);
                        }
                    }
                    break;
                }
            }
        }

        @Override
        public void onBleNotificationStatus(BluetoothDevice device, UUID serviceUuid, UUID characteristicUuid, boolean bEnabled) {
            //Callback: BLE enable result
            if (serverUUID.equals(serviceUuid) && notifyCharacteristicUUID.equals(characteristicUuid) && mUIHandler.hasMessages(MSG_ENABLE_CUSTOM_UUID)) {
                mUIHandler.removeMessages(MSG_ENABLE_CUSTOM_UUID);
                //Custom UUID enable result
                isEnableOk = bEnabled;
                //Custom UUID enable flow complete; data can now be sent to the custom channel
                //TODO: the device connected state can be called back here
            }
        }

        @Override
        public void onBleDataNotification(BluetoothDevice device, UUID serviceUuid, UUID characteristicsUuid, byte[] data) {
            if (serverUUID.equals(serviceUuid) && notifyCharacteristicUUID.equals(characteristicsUuid)) {
                //Data notified by the device goes through the custom service channel
                //TODO: can be called back for upper-layer use
            }
        }
    };
}
