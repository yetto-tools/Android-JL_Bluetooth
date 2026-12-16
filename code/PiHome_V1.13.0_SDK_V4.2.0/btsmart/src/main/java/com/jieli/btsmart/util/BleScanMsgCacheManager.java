package com.jieli.btsmart.util;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.BleScanMessage;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.utils.JL_Log;

import java.util.HashMap;
import java.util.Map;

/**
 * @ClassName: BleScanMsgCacheUtil
 * @Description: description of the Java class's purpose
 * @Author: ZhangHuanMing
 * @CreateDate: 2022/5/19 11:35
 */
public class BleScanMsgCacheManager extends BTRcspEventCallback {
    private final String TAG = this.getClass().getSimpleName();
    private static BleScanMsgCacheManager instance;
    private final Map<String, BleScanMessage> sBleScanMessageMap = new HashMap<>();

    public static BleScanMsgCacheManager getInstance() {
        if (instance == null) {
            instance = new BleScanMsgCacheManager();
        }
        return instance;
    }

    /**
     * Device discovered callback
     *
     * @param device         Bluetooth device
     * @param bleScanMessage device advertising packet info; classic Bluetooth has no Adv info
     */
    @Override
    public void onDiscovery(BluetoothDevice device, BleScanMessage bleScanMessage) {
        super.onDiscovery(device, bleScanMessage);
        JL_Log.d(TAG, "onDiscovery: device:" + device + " bleScanMessage: " + bleScanMessage);
        sBleScanMessageMap.put(device.getAddress(), bleScanMessage);
    }

    public BleScanMessage getBleScanMessage(BluetoothDevice device) {
        return sBleScanMessageMap.get(device.getAddress());
    }

    public BleScanMessage getBleScanMessage(String address) {
        return sBleScanMessageMap.get(address);
    }
}
