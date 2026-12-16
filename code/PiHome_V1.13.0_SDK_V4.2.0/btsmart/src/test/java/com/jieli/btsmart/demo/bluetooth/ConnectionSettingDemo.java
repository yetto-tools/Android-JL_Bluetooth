package com.jieli.btsmart.demo.bluetooth;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.BluetoothOption;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.utils.BluetoothUtil;

import java.util.UUID;

/**
 * ConnectionSettingDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Device connection settings example code
 * @since 2024/12/9
 */
class ConnectionSettingDemo {

    void onlyConnectBle() {
        BluetoothOption option = BluetoothOption.createDefaultOption();
        option.setEnterLowPowerMode(true) //Set no filter rules
                .setMandatoryUseBLE(true); //Set no filter rules
        //Configure SDK parameters
//        Context context = null;
//        RCSPController.init(context, option);
        RCSPController.getInstance().configure(option);
    }

    void modifyBleUUID() {
        BluetoothOption option = BluetoothOption.createDefaultOption();
        option.setBleUUID(UUID.fromString("your service UUID"),
                UUID.fromString("your write characteristic UUID"),
                UUID.fromString("your notify characteristic UUID"));
        //Configure SDK parameters
//        Context context = null;
//        RCSPController.init(context, option);
        RCSPController.getInstance().configure(option);
    }

    void modifySppUUID() {
        BluetoothOption option = BluetoothOption.createDefaultOption();
        option.setSppUUID(UUID.fromString("your custom SPP UUID"));
        //Configure SDK parameters
//        Context context = null;
//        RCSPController.init(context, option);
        RCSPController.getInstance().configure(option);
    }


    void getClassicDeviceConnection() {
        BluetoothDevice device = BluetoothUtil.getRemoteDevice("device classic Bluetooth address");
        if (null == device) return;
        int state = RCSPController.getInstance().getBtOperation().isConnectedByProfile(device);
        //state can have the following values:
//        BluetoothProfile.STATE_DISCONNECTED  --- not connected
//        BluetoothProfile.STATE_CONNECTING    --- connecting
//        BluetoothProfile.STATE_CONNECTED     --- connected
//        BluetoothProfile.STATE_DISCONNECTING --- disconnecting
    }

    void supportCTKDConnection() {
        BluetoothOption option = BluetoothOption.createDefaultOption();
        option.setSupportCTKD(true); //Enable one-tap connection support
        //Configure SDK parameters
//        Context context = null;
//        RCSPController.init(context, option);
        RCSPController.getInstance().configure(option);
    }
}
