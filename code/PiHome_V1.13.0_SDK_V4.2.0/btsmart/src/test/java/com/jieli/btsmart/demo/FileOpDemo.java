package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.file.op.CreateFileParam;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.impl.rcsp.file.FileOpImpl;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnTaskStateListener;
import com.jieli.filebrowse.bean.SDCardBean;

import java.io.File;
import java.util.List;

/**
 * FileOpDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc File operation example code
 * @since 2024/6/21
 */
class FileOpDemo {


    public void createBigFile(File file) {
        //Step1. Create the file operation implementation class
        FileOpImpl fileOp = FileOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to create a large file
        //file --- file
        final List<SDCardBean> onlineStorages = fileOp.getOnlineStorage();
        SDCardBean storage = null;
        if (null != onlineStorages) {
            for (SDCardBean sdCardBean : onlineStorages) {
                if (sdCardBean.isFlash() && sdCardBean.isOnline()) {
                    storage = sdCardBean;
                    break;
                }
            }
        }
        if (null == file || null == storage) return;
        CreateFileParam param = new CreateFileParam(RCSPController.getInstance().getUsingDevice(), file, storage);
        fileOp.createBigFile(param, new OnTaskStateListener() {
            @Override
            public void onStart() {
                //Callback: large file transfer started
            }

            @Override
            public void onProgress(int progress) {
                //Callback: large file transfer progress
            }

            @Override
            public void onStop() {
                //Callback: large file transfer ended
            }

            @Override
            public void onCancel(int reason) {
                //Callback: large file transfer aborted
            }

            @Override
            public void onError(int code, String message) {
                //Callback: large file transfer error
                //code --- error code
                //message --- error description
            }
        });
    }


    public void cancelBigFileTransfer(){
        //Step1. Create the file operation implementation class
        FileOpImpl fileOp = FileOpImpl.instance(RCSPController.getInstance().getRcspOp());
        //Step2. Call the interface to cancel the large file transfer
        //This only succeeds during a large file transfer; use fileOp.isFileOperating() to check whether a file operation is in progress
        fileOp.cancelBigFileTransfer(RCSPController.getInstance().getUsingDevice(), 0, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded and result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed and error info
            }
        });
    }
}
