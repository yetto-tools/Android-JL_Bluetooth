package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.base.CommandBase;
import com.jieli.bluetooth.bean.command.custom.CustomCmd;
import com.jieli.bluetooth.bean.parameter.CustomParam;
import com.jieli.bluetooth.bean.response.CustomResponse;
import com.jieli.bluetooth.constant.Command;
import com.jieli.bluetooth.constant.ErrorCode;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.bluetooth.RcspCommandCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.tool.DeviceStatusManager;
import com.jieli.bluetooth.utils.CommandBuilder;

import org.junit.Test;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Custom command test
 * @since 2021/12/2
 */
public class CustomCmdDemo {


    @Test
    void sendCustomCmd(byte[] data) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Create a custom command
        CommandBase customCmd = CommandBuilder.buildCustomCmd(data);
        //Send the custom command and wait for the result callback
        controller.sendRcspCommand(controller.getUsingDevice(), customCmd, new RcspCommandCallback() {
            @Override
            public void onCommandResponse(BluetoothDevice device, CommandBase cmd) {
                if (cmd.getStatus() != StateCode.STATUS_SUCCESS) { //Firmware replied with a failure status
                    BaseError error = new BaseError(ErrorCode.SUB_ERR_RESPONSE_BAD_STATUS, "Device response an bad status : " + cmd.getStatus());
                    error.setOpCode(Command.CMD_EXTRA_CUSTOM);
                    onErrCode(device, error);
                    return;
                }
                //Send-success callback; the device needs a reply
                CustomCmd customCmd = (CustomCmd) cmd;
                CustomResponse response = customCmd.getResponse();
                if (null == response) return;
                byte[] data = response.getData(); //Custom reply data
                //Process the device's reply data
            }

            @Override
            public void onErrCode(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    @Test
    void receiveCustomCmd() {
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onDeviceCommand(BluetoothDevice device, CommandBase cmd) {
                //The command sent by the device will be called back here
                if (cmd.getId() == Command.CMD_EXTRA_CUSTOM) { //Only handle custom command data
                    CustomCmd customCmd = (CustomCmd) cmd;
                    CustomParam param = customCmd.getParam();
                    boolean isNeedResponse = cmd.getType() == CommandBase.FLAG_HAVE_PARAMETER_AND_RESPONSE || cmd.getType() == CommandBase.FLAG_NO_PARAMETER_AND_RESPONSE;
                    if (null == param) {
                        if (isNeedResponse) { //Reply needed
                            byte[] responseData = new byte[0]; //Reply data can be set
                            customCmd.setParam(new CustomParam(responseData));
                            customCmd.setStatus(StateCode.STATUS_SUCCESS);
                            controller.sendRcspResponse(device, customCmd); //Send command reply
                        }
                        return;
                    }
                    byte[] data = param.getData(); //Custom data
                    //parseCustomData(data);
                    if (isNeedResponse) { //Reply needed
                        byte[] responseData = new byte[0]; //Reply data can be set
                        customCmd.setParam(new CustomParam(responseData));
                        customCmd.setStatus(StateCode.STATUS_SUCCESS);
                        controller.sendRcspResponse(device, customCmd); //Send command reply
                    }
                }
            }
        });
    }

    public void calcCustomDataLimit() {
        //Get the currently operated device
        BluetoothDevice device = RCSPController.getInstance().getUsingDevice();
        //Get the maximum send value
        int max = DeviceStatusManager.getInstance().getMaxReceiveMtu(device);
        //Compute the maximum length of custom data
        int size = max - 20;
    }
}
