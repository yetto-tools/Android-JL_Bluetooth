package com.jieli.btsmart.data.model.mydevice;

public class MyDeviceInfoItemData {
    private String mName;//Device name
    private int mDeviceInfoType;//sdkType
    private boolean mConnectState;//Connection state
    private int mProtocolType;//Connection method: BLE, SPP
    private String address; //Bluetooth device address
    private int mAdvVersion;//Advertising packet version
    private int pid;
    private int vid;
    private int uid;

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getmName() {
        return mName;
    }

    public void setmName(String mName) {
        this.mName = mName;
    }

    public int getmDeviceInfoType() {
        return mDeviceInfoType;
    }

    public void setmDeviceInfoType(int mDeviceInfoType) {
        this.mDeviceInfoType = mDeviceInfoType;
    }

    public int getAdvVersion() {
        return mAdvVersion;
    }

    public void setAdvVersion(int advVersion) {
        mAdvVersion = advVersion;
    }

    public boolean ismConnectState() {
        return mConnectState;
    }

    public void setmConnectState(boolean mConnectState) {
        this.mConnectState = mConnectState;
    }

    public int getmProtocolType() {
        return mProtocolType;
    }

    public void setmProtocolType(int mProtocolType) {
        this.mProtocolType = mProtocolType;
    }

    public int getPid() {
        return pid;
    }

    public int getUid() {
        return uid;
    }

    public int getVid() {
        return vid;
    }

    public void setPid(int pid) {
        this.pid = pid;
    }

    public void setUid(int uid) {
        this.uid = uid;
    }

    public void setVid(int vid) {
        this.vid = vid;
    }
}
