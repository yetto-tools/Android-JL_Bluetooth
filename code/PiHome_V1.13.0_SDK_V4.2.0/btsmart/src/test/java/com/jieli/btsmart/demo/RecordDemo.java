package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.record.RecordParam;
import com.jieli.bluetooth.bean.record.RecordState;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.impl.rcsp.record.RecordOpImpl;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.bluetooth.interfaces.rcsp.record.OnRecordStateCallback;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Recording example code
 * @since 2023/2/6
 */
public class RecordDemo {

    private RecordOpImpl mRecordOp;

    private final OnRecordStateCallback recordStateCallback = (device, state) -> {
        switch (state.getState()) {
            case RecordState.RECORD_STATE_IDLE:  //Idle or ended
                int reason = state.getReason();  //End reason
                if (reason == RecordState.REASON_NORMAL) { //Recording complete
                    byte[] voiceData = state.getVoiceData(); //All recording data
                } else { //Recording failed, error code

                }
                break;
            case RecordState.RECORD_STATE_START: //Start recording
                RecordParam param = state.getRecordParam(); //Recording parameters
                //param.getVoiceType(); //Data format
                //param.getSampleRate(); //Sample rate
                //param.getVadWay();   //Sentence segmentation method
                break;
            case RecordState.RECORD_STATE_WORKING: //Recording
                RecordParam recordParam = state.getRecordParam(); //Recording parameters
                byte[] data = state.getVoiceDataBlock(); //Recording data
                break;
        }
    };

    public void init() {
        //Get the recording feature operation object
        mRecordOp = RecordOpImpl.getInstance(RCSPController.getInstance().getRcspOp());
        //Register the recording event callback
        mRecordOp.addOnRecordStateCallback(recordStateCallback);
    }

    public void startRecord() {
        if (null == mRecordOp) {
            System.out.println("Not initialized yet!!!");
            return;
        }
        BluetoothDevice device = RCSPController.getInstance().getUsingDevice();
        if(mRecordOp.isRecording(device)){
            System.out.println("Recording in progress");
            return;
        }
        //Recording parameters
        //voiceType --- data format
        //sampleRate --- sample rate
        //vadWay --- sentence segmentation method
        RecordParam param = new RecordParam(RecordParam.VOICE_TYPE_OPUS, RecordParam.SAMPLE_RATE_16K, RecordParam.VAD_WAY_DEVICE);
        //Run the recording feature
        mRecordOp.startRecord(device, param, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                //error --- error info
            }
        });
    }

    public void stopRecord() {
        if (null == mRecordOp) {
            System.out.println("Not initialized yet!!!");
            return;
        }
        mRecordOp.stopRecord(RCSPController.getInstance().getUsingDevice(), RecordState.REASON_NORMAL, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                //error --- error info
            }
        });
    }


    public void release() {
        if (null != mRecordOp) {
            mRecordOp.removeOnRecordStateCallback(recordStateCallback);
            mRecordOp.destroy();
            mRecordOp = null;
        }
    }
}
