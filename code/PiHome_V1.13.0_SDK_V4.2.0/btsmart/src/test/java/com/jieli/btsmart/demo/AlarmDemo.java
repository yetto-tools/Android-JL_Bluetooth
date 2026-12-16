package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.command.AlarmExpandCmd;
import com.jieli.bluetooth.bean.device.alarm.AlarmBean;
import com.jieli.bluetooth.bean.device.alarm.AlarmListInfo;
import com.jieli.bluetooth.bean.device.alarm.AuditionParam;
import com.jieli.bluetooth.bean.device.alarm.DefaultAlarmBell;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;

import java.util.List;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Alarm test
 * @since 2021/12/2
 */
public class AlarmDemo {

    public void syncTime() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the time-sync feature and wait for the result callback
        controller.syncTime(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void readAlarmList() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onAlarmListChange(BluetoothDevice device, AlarmListInfo alarmListInfo) {
                //The alarm list info will be called back here
            }
        });
        //Run the get-alarm-list feature and wait for the result callback
        controller.readAlarmList(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onAlarmListChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void addOrModifyAlarm(AlarmBean alarm) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the add/modify alarm feature and wait for the result callback
        controller.addOrModifyAlarm(controller.getUsingDevice(), alarm, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void deleteAlarm(AlarmBean alarm) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the delete-alarm feature and wait for the result callback
        controller.deleteAlarm(controller.getUsingDevice(), alarm, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void readAlarmDefaultBellList() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {

            @Override
            public void onAlarmDefaultBellListChange(BluetoothDevice device, List<DefaultAlarmBell> bells) {
                //The default alarm ringtone list info will be called back here
            }
        });
        //Run the get-default-alarm-ringtone-list feature and wait for the result callback
        controller.readAlarmDefaultBellList(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The result is delivered via the BTRcspEventCallback#onAlarmDefaultBellListChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void readAlarmBellArgs(byte alarmIndex) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //alarmIndex - alarm index
        //Run the feature to get a given alarm's ringtone parameters and wait for the result callback
        controller.readAlarmBellArgs(controller.getUsingDevice(), alarmIndex, new OnRcspActionCallback<List<AlarmExpandCmd.BellArg>>() {
            @Override
            public void onSuccess(BluetoothDevice device, List<AlarmExpandCmd.BellArg> message) {
                //Success callback
                //message - ringtone parameters
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void setAlarmBellArg(AlarmExpandCmd.BellArg alarmBellArg) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //alarmBellArg - obtained by reading the alarm ringtone parameters
        //Run the feature to set a given alarm's ringtone parameters and wait for the result callback
        controller.setAlarmBellArg(controller.getUsingDevice(), alarmBellArg, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }



    public void auditionAlarmBell(AuditionParam param) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the alarm ringtone preview feature and wait for the result callback
        controller.auditionAlarmBell(controller.getUsingDevice(), param, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void stopAlarmBell() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the stop-alarm-ringtone-preview feature and wait for the result callback
        controller.stopAlarmBell(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }
}
