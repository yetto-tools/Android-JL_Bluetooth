package com.jieli.btsmart.demo.bluetooth;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.history.HistoryBluetoothDevice;
import com.jieli.bluetooth.impl.JL_BluetoothManager;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.IActionCallback;
import com.jieli.bluetooth.interfaces.OnReconnectHistoryRecordListener;

import java.util.List;

/**
 * HistoryManagerDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc History record management example code
 * @since 2024/12/7
 */
class HistoryManagerDemo {

    void getHistoryDeviceList() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        //Get the history record list
        final List<HistoryBluetoothDevice> historyDevices = btManager.getHistoryBluetoothDeviceList();
    }

    void reconnectHistory() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        HistoryBluetoothDevice history = null; //History record; must not be null
        int timeout = 45 * 1000; //Reconnect timed out
        //Run the reconnect-history-record operation
        btManager.reconnectHistoryBluetoothDevice(history, timeout, new OnReconnectHistoryRecordListener() {
            @Override
            public void onSuccess(HistoryBluetoothDevice history) {
                //Callback: reconnect history record succeeded
            }

            @Override
            public void onFailed(HistoryBluetoothDevice history, BaseError error) {
                //Callback: reconnect history record failed
                //history --- history record
                //error   --- error info
            }
        });
    }

    void removeHistory() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        HistoryBluetoothDevice history = null; //History record; must not be null
        //Run the delete-history-record operation
        btManager.removeHistoryDevice(history, new IActionCallback<HistoryBluetoothDevice>() {
            @Override
            public void onSuccess(HistoryBluetoothDevice message) {
                //Callback: delete history record succeeded
            }

            @Override
            public void onError(BaseError error) {
                //Callback: delete history record failed
                //error   --- error info
            }
        });
    }


    void clearAllHistories() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        //Run the clear-all-history-records operation
        btManager.clearHistoryDeviceRecord();
        //Note: after clearing, the history record list must be updated again
        final List<HistoryBluetoothDevice> historyDevices = btManager.getHistoryBluetoothDeviceList();
    }

    void stopReconnectFlow() {
        //Get the Bluetooth operation object
        final JL_BluetoothManager btManager = RCSPController.getInstance().getBluetoothManager();
        if (null == btManager) return; //Custom Bluetooth implementation; btManager is null
        if (btManager.isReconnecting()) { //Reconnecting to device
            btManager.stopReconnect(); //Stop the reconnect flow
        }
    }
}
