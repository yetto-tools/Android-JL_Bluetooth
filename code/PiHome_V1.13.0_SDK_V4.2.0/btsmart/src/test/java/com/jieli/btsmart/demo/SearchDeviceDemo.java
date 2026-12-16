package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;
import android.content.Context;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.base.CommandBase;
import com.jieli.bluetooth.bean.command.search_dev.SearchDevCmd;
import com.jieli.bluetooth.bean.parameter.SearchDevParam;
import com.jieli.bluetooth.bean.response.SearchDevStatusResponse;
import com.jieli.bluetooth.constant.Constants;
import com.jieli.bluetooth.constant.ErrorCode;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.JL_BluetoothManager;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.bluetooth.RcspCommandCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.bluetooth.utils.BluetoothUtil;
import com.jieli.bluetooth.utils.CommandBuilder;
import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.data.model.basic.CombineData;

import org.junit.Test;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Find-device test
 * @since 2021/12/2
 */
public class SearchDeviceDemo {

    @Test
    public void searchDevice(int way) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //way : 0 -- all  1 -- left  2 -- right
        //Run the device search feature and wait for the result callback
        controller.searchDev(controller.getUsingDevice(), Constants.RING_OP_OPEN, 60, way, Constants.RING_PLAYER_APP, new OnRcspActionCallback<Boolean>() {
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

    @Test
    public void searchPhone() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onSearchDevice(BluetoothDevice device, SearchDevParam searchDevParam) {
                if (searchDevParam.getOp() == Constants.RING_OP_OPEN) { //open ring
                    int timeout = searchDevParam.getTimeoutSec();//timeout, unit : second
                    int player = searchDevParam.getPlayer(); //player (0 --- app play ring  1 --- device play ring)
                } else {
                    //close ring
                }
            }
        });
    }

    @Test
    public void stopSearch() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Run the stop-device-search feature and wait for the result callback
        controller.stopSearchDevice(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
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

    public void syncSearchDeviceStatus() {
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the connected and in-use device
        final BluetoothDevice device = controller.getUsingDevice();
        //Run the sync find-device state feature and wait for the callback
        controller.syncSearchDeviceStatus(device, new OnRcspActionCallback<SearchDevStatusResponse>() {
            @Override
            public void onSuccess(BluetoothDevice device, SearchDevStatusResponse message) {
                //Success callback
                //message -- queried device state
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    public void syncSearchDeviceStatusV0(Context context) {
        //Step0: get the JL_BluetoothManager object
        final JL_BluetoothManager manager = JL_BluetoothManager.getInstance(context);
        //Get the connected and in-use device
        final BluetoothDevice device = manager.getConnectedDevice();
        //Step1: build the command --- query the find-device state
        CommandBase searchDevStatus = CommandBuilder.buildSearchDevStatusCmd();
        //Step2: run the query find-device state feature and wait for the result callback
        manager.sendRcspCommand(device, searchDevStatus, new RcspCommandCallback() {
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                //Step3: check the device state
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Abnormal device state; handle the exception
                    onErrCode(device, new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device reply an bad status: " + cmd.getStatus()));
                    return;
                }
                //Success callback
                SearchDevCmd searchDevCmd = (SearchDevCmd) cmd;
                SearchDevStatusResponse response = (SearchDevStatusResponse) searchDevCmd.getResponse();
                //response -- queried device state
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }
}
