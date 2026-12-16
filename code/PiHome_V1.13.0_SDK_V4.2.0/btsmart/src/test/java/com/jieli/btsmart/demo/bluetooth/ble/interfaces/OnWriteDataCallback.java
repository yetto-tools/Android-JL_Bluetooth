package com.jieli.btsmart.demo.bluetooth.ble.interfaces;

import android.bluetooth.BluetoothDevice;

import java.util.UUID;

/**
 * Write-data result callback
 *
 * @author zqjasonZhong
 * @date 2019/9/25
 */
public interface OnWriteDataCallback {

    /**
     * Callback: BLE send result
     *
     * @param device             Bluetooth device
     * @param serviceUUID        service UUID
     * @param characteristicUUID characteristic UUID
     * @param result             send result
     * @param data               data sent
     */
    void onBleResult(BluetoothDevice device, UUID serviceUUID, UUID characteristicUUID, boolean result, byte[] data);
}
