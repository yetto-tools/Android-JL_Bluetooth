package com.jieli.btsmart.data.listeners;

import android.view.View;

import com.jieli.bluetooth.bean.history.HistoryBluetoothDevice;

/**
 * Location-flag trigger listener
 *
 * @author zqjasonZhong
 * @since 2020/9/28
 */
public interface OnLocationItemListener {

    void onItemClick(View view, int position, HistoryBluetoothDevice device);
}
