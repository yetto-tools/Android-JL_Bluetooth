package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.RcspAuth;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.bluetooth.BluetoothCallbackImpl;

import org.junit.Test;

import java.util.UUID;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Device authentication example
 * @since 2022/12/29
 */
public class AuthDemo {
    private final RCSPController controller = RCSPController.getInstance();
    private RcspAuth mRcspAuth;
    private final boolean isDeviceAuth = true; //Whether device authentication is needed
    private boolean isAuthing;                //Whether to perform device authentication

    /**
     * Initialize device authentication
     */
    @Test
    public void initAuth() {
        mRcspAuth = new RcspAuth(new RcspAuth.IRcspAuthOp() {
            @Override
            public boolean sendAuthDataToDevice(BluetoothDevice device, byte[] data) {
                return controller.sendDataToDevice(device, data);
            }
        }, new RcspAuth.OnRcspAuthListener() {
            @Override
            public void onInitResult(boolean result) {
                //Callback: initialization result
            }

            @Override
            public void onAuthSuccess(BluetoothDevice device) {
                //Device authentication succeeded
                isAuthing = false;
            }

            @Override
            public void onAuthFailed(BluetoothDevice device, int code, String message) {
                //Device authentication failed
                isAuthing = false;
            }
        });
    }

    /**
     * Process authentication data
     */
    @Test
    public void handleDeviceAuth() {
        if (mRcspAuth == null) return;
        controller.getBtOperation().registerBluetoothCallback(new BluetoothCallbackImpl() {
            @Override
            public void onConnection(BluetoothDevice device, int status) {
                if (status == StateCode.CONNECTION_OK) { //Device connected successfully
                    if (isDeviceAuth) { //Check whether the device needs device authentication
                        isAuthing = mRcspAuth.startAuth(device);
                        if (!isAuthing) {
                            //Failed to start device authentication
                            controller.disconnectDevice(device);
                        } else {
                            //Device authentication started successfully
                        }
                    }
                    controller.getBtOperation().unregisterBluetoothCallback(this);
                }
            }

            @Override
            public void onBleDataNotification(BluetoothDevice device, UUID serviceUuid, UUID characteristicsUuid, byte[] data) {
                if (isAuthing) {
                    //Process BLE authentication data
                    mRcspAuth.handleAuthData(device, data);
                }
            }

            @Override
            public void onSppDataNotification(BluetoothDevice device, byte[] data) {
                if (isAuthing) {
                    //Process SPP authentication data
                    mRcspAuth.handleAuthData(device, data);
                }
            }
        });
    }

    /**
     * Release the authentication object
     */
    @Test
    public void releaseAuth() {
        if (mRcspAuth != null) {
            mRcspAuth.destroy();
            mRcspAuth = null;
        }
    }

}
