package com.jieli.btsmart.demo.translation;

import android.bluetooth.BluetoothDevice;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.translation.AudioData;
import com.jieli.bluetooth.bean.translation.TranslationMode;
import com.jieli.bluetooth.constant.Constants;
import com.jieli.bluetooth.constant.ErrorCode;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.impl.rcsp.translation.TranslationImpl;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.bluetooth.interfaces.rcsp.translation.TranslationCallback;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * TranslationDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Translation feature example code
 * @since 2025/1/5
 */
public class TranslationDemo {

    private TranslationImpl translationImpl;

    private void init() {
        translationImpl = new TranslationImpl(RCSPController.getInstance().getRcspOp(),
                new TranslationInitDemo.CustomAITranslation());
        boolean isSupportTranslation = translationImpl.isSupportTranslation();
        if(!isSupportTranslation){ //Translation feature not supported
            translationImpl.destroy();
            translationImpl = null;
            return;
        }
        final TranslationCallback callback = new TranslationCallback() {
            @Override
            public void onModeChange(@NonNull BluetoothDevice device, @NonNull TranslationMode mode) {
                //Callback: translation mode changed
            }

            @Override
            public void onReceiveAudioData(@NonNull BluetoothDevice device, @NonNull AudioData audioData) {
                //Callback: received audio data
            }

            @Override
            public void onError(BluetoothDevice device, int code, String message) {
                //Callback: error event
            }
        };
        translationImpl.addTranslationCallback(callback);
    }

    private void destroy() {
        if (null != translationImpl) {
            translationImpl.destroy();
            translationImpl = null;
        }
    }

    private void enterMode() {
        if (null == translationImpl || !translationImpl.isSupportTranslation()) {
            System.out.println("TranslationImpl is not initialized or the device does not support translation functionality.");
            return;
        }
        //Build the translation mode info
        TranslationMode mode = new TranslationMode(TranslationMode.MODE_RECORDING_TRANSLATION,
                Constants.AUDIO_TYPE_OPUS);
        //Run the enter-mode operation
        translationImpl.enterMode(mode, new TranslationCallback() {
            @Override
            public void onModeChange(@NonNull BluetoothDevice device, @NonNull TranslationMode mode) {
                //Callback: translation mode changed
            }

            @Override
            public void onReceiveAudioData(@NonNull BluetoothDevice device, @NonNull AudioData audioData) {
                //Callback: received audio data
            }

            @Override
            public void onError(BluetoothDevice device, int code, String message) {
                //Callback: error event
                if (code == ErrorCode.SUB_ERR_RESPONSE_BAD_RESULT) { //Error result
                    if(message == null) return;
                    Pattern pattern = Pattern.compile("result : (\\d+),");
                    Matcher matcher = pattern.matcher(message);
                    if(matcher.find()){
                        String value = matcher.group(1);
                        if(TextUtils.isDigitsOnly(value)){
                            try {
                               int result =  Integer.parseInt(value);
                               switch (result){
                                   case StateCode.RESULT_IN_PROGRESS:
                                       break;
                                   case StateCode.RESULT_INVALID_PARAM:
                                       break;
                                   case StateCode.RESULT_DEVICE_IN_CALL:
                                       break;
                                   case StateCode.RESULT_DEVICE_IN_AUDIO_PLAYING:
                                       break;
                                   case StateCode.RESULT_DEVICE_IS_BUSY:
                                       break;
                                   case StateCode.RESULT_FAILED:
                                       break;
                               }
                            }catch (Exception e){
                                e.printStackTrace();
                            }
                        }
                    }
                }
            }
        });
    }

    private void exitMode() {
        if (null == translationImpl || !translationImpl.isSupportTranslation()) {
            System.out.println("TranslationImpl is not initialized or the device does not support translation functionality.");
            return;
        }
        //Not in translation mode
        if (!translationImpl.isWorking()) {
            System.out.println("Not in translation mode.");
            return;
        }
        //Run the exit-mode operation
        translationImpl.exitMode(new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Callback: operation succeeded
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
            }
        });
    }
}
