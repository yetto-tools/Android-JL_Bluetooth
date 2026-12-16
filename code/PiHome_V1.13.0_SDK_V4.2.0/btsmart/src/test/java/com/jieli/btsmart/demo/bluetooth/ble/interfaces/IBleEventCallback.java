package com.jieli.btsmart.demo.bluetooth.ble.interfaces;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGattService;

import com.jieli.btsmart.demo.bluetooth.ble.model.BleScanInfo;

import java.util.List;
import java.util.UUID;

/**
 * BLE event callback
 *
 * @author zqjasonZhong
 * @since 2020/7/16
 */
public interface IBleEventCallback {

    /**
     * Bluetooth adapter on/off callback
     *
     * @param bEnabled on/off
     */
    void onAdapterChange(boolean bEnabled);

    /**
     * Callback for the Bluetooth device search state
     *
     * @param bStart search state
     */
    void onDiscoveryBleChange(boolean bStart);

    /**
     * Callback when a Bluetooth device is discovered
     *
     * @param device      Bluetooth device object
     * @param bleScanInfo BLE scan data
     */
    void onDiscoveryBle(BluetoothDevice device, BleScanInfo bleScanInfo);

    /**
     * BLE connection state callback
     *
     * @param device Bluetooth device object
     * @param status connection state
     */
    void onBleConnection(BluetoothDevice device, int status);

    /**
     * BLE service discovery callback
     *
     * @param device   Bluetooth device object
     * @param status   state
     * @param services service list
     */
    void onBleServiceDiscovery(BluetoothDevice device, int status, List<BluetoothGattService> services);

    /**
     * BLE characteristic state callback
     *
     * @param device             Bluetooth device object
     * @param serviceUuid        service UUID
     * @param characteristicUuid characteristic UUID
     * @param status             state
     */
    void onBleNotificationStatus(BluetoothDevice device, UUID serviceUuid, UUID characteristicUuid, int status);

    /**
     * BLE MTU change callback
     *
     * @param device Bluetooth device object
     * @param block  negotiated MTU
     * @param status state
     */
    void onBleDataBlockChanged(BluetoothDevice device, int block, int status);

    /**
     * BLE data callback
     *
     * @param device              Bluetooth device object
     * @param serviceUuid         service UUID
     * @param characteristicsUuid characteristic UUID
     * @param data                data
     */
    void onBleDataNotification(BluetoothDevice device, UUID serviceUuid, UUID characteristicsUuid, byte[] data);

    /**
     * BLE write data callback
     *
     * @param device              Bluetooth device object
     * @param serviceUuid         service UUID
     * @param characteristicsUuid characteristic UUID
     * @param data                data
     * @param status              state
     */
    void onBleWriteStatus(BluetoothDevice device, UUID serviceUuid, UUID characteristicsUuid, byte[] data, int status);

    /**
     * BLE connection parameter callback
     *
     * @param device   Bluetooth device object
     * @param interval send interval
     * @param latency  latency parameter
     * @param timeout  timeout
     * @param status   state
     */
    void onConnectionUpdated(BluetoothDevice device, int interval, int latency, int timeout, int status);
}
