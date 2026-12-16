package com.jieli.btsmart.data.model.device;

import androidx.annotation.NonNull;

import com.jieli.bluetooth.bean.history.HistoryBluetoothDevice;
import com.jieli.bluetooth.bean.response.ADVInfoResponse;

/**
 * Device from connection history
 *
 * @author zqjasonZhong
 * @since 2020/9/28
 */
public class HistoryDevice {
    public static final int STATE_DISCONNECT = 0;    //Device not connected
    public static final int STATE_CONNECTING = 1;    //Device connecting
    public static final int STATE_CONNECTED = 2;     //Device connected
    public static final int STATE_NEED_OTA = 3;      //Device needs an upgrade
    public static final int STATE_RECONNECT = 4;     //Reconnecting to device

    private final HistoryBluetoothDevice mDevice;
    private ADVInfoResponse mADVInfo;
    private int state;


    public HistoryDevice(@NonNull HistoryBluetoothDevice device) {
        this(device, null);
    }

    public HistoryDevice(@NonNull HistoryBluetoothDevice device, ADVInfoResponse advInfo) {
        this.mDevice = device;
        setADVInfo(advInfo);
    }

    @NonNull
    public HistoryBluetoothDevice getDevice() {
        return mDevice;
    }

    public ADVInfoResponse getADVInfo() {
        return mADVInfo;
    }

    public HistoryDevice setADVInfo(ADVInfoResponse ADVInfo) {
        mADVInfo = ADVInfo;
        return this;
    }

    public int getState() {
        return state;
    }

    public HistoryDevice setState(int state) {
        this.state = state;
        return this;
    }

    @Override
    public String toString() {
        return "HistoryDevice{" +
                "mDevice=" + mDevice +
                ", mADVInfo=" + mADVInfo +
                ", state=" + state +
                '}';
    }
}
