package com.jieli.btsmart.demo;

import android.bluetooth.BluetoothDevice;

import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.base.VoiceMode;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.device.voice.AdaptiveData;
import com.jieli.bluetooth.bean.device.voice.SceneDenoising;
import com.jieli.bluetooth.bean.device.voice.SmartNoPick;
import com.jieli.bluetooth.bean.device.voice.VocalBooster;
import com.jieli.bluetooth.bean.device.voice.VoiceFunc;
import com.jieli.bluetooth.bean.device.voice.WindNoiseDetection;
import com.jieli.bluetooth.bean.response.ADVInfoResponse;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnAdaptiveANCListener;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.bluetooth.utils.CHexConver;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc ANC settings test
 * @since 2021/12/2
 */
public class ANCDemo {


    public void getAllVoiceModes() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onVoiceModeList(BluetoothDevice device, List<VoiceMode> voiceModes) {
                //The noise-processing info list will be called back here
            }
        });
        //Run the get-all-noise-processing-info feature and wait for the result callback
        controller.getAllVoiceModes(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The data is delivered via the BTRcspEventCallback#onVoiceModeList callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void getCurrentVoiceMode() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Register the Bluetooth RCSP event listener
        controller.addBTRcspEventCallback(new BTRcspEventCallback() {
            @Override
            public void onCurrentVoiceMode(BluetoothDevice device, VoiceMode voiceMode) {
                //The current noise-processing mode info will be called back here
            }
        });
        //Run the get-current-noise-processing-mode feature and wait for the result callback
        controller.getCurrentVoiceMode(controller.getUsingDevice(), new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Success callback
                //The data is delivered via the BTRcspEventCallback#onCurrentVoiceMode callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void setCurrentVoiceMode(VoiceMode voiceMode) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //voiceMode - noise-processing mode
        //Run the set-current-noise-processing-mode feature and wait for the result callback
        controller.setCurrentVoiceMode(controller.getUsingDevice(), voiceMode, new OnRcspActionCallback<Boolean>() {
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


    public void changeVoiceModeList(int[] modes) {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Noise mode switching requires at least 2 modes
        if (modes == null || modes.length < 2) return;
        //Set the mode switching order
        int value = 0x00;
        for (int mode : modes) {
            byte bit = (byte) (mode & 0xff);
            value = value | (0x01 << bit);
        }
        //Run the set-mode-switching-order feature and wait for the result callback
        controller.modifyDeviceSettingsInfo(controller.getUsingDevice(), AttrAndFunCode.ADV_TYPE_ANC_MODE_LIST, CHexConver.intToBigBytes(value), new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Success callback
                //After success, the result can be obtained
                controller.getDeviceSettingsInfo(device, 0x01 << AttrAndFunCode.ADV_TYPE_ANC_MODE_LIST, new OnRcspActionCallback<ADVInfoResponse>() {
                    @Override
                    public void onSuccess(BluetoothDevice device, ADVInfoResponse message) {
//                        message.getModes();//Noise mode switching order
                    }

                    @Override
                    public void onError(BluetoothDevice device, BaseError error) {
                        //Failure callback
                        //error - error info
                    }
                });
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }


    public void setKeyFunction() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        List<ADVInfoResponse.KeySettings> list = new ArrayList<>(); //Obtained from the device settings info
        list.get(0).setFunction(AttrAndFunCode.KEY_FUNC_ID_SWITCH_ANC_MODE); //anc
        //Set the key function to switch ANC settings and wait for the result callback
        controller.configKeySettings(controller.getUsingDevice(), list, new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                //Success callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Failure callback
                //error - error info
            }
        });
    }

    /// Adaptive ANC algorithm

    public boolean isSupportAdaptiveANC() {
        //Get the RCSPController object
        RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        //Check whether the device supports the adaptive ANC algorithm
        return controller.isSupportAdaptiveANC(usingDevice);
    }


    public void getAdaptiveANCData() {
        if (!isSupportAdaptiveANC()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return; //Device not initialized
        boolean isForceRead = true; //Whether to force a read
        //Get cached adaptive ANC state info
        AdaptiveData adaptiveData = deviceInfo.getAdaptiveData();
        if (!isForceRead && null != adaptiveData) return; //Cached info already exists
        final BTRcspEventCallback eventCallback = new BTRcspEventCallback() {
            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                if (null == device || null == voiceFunc) return;
                if (voiceFunc instanceof AdaptiveData) {
                    //Call back adaptive ANC data
                    controller.removeBTRcspEventCallback(this);
                }
            }
        };
        //Register the RCSP event listener
        controller.addBTRcspEventCallback(eventCallback);
        //Run the interface to get adaptive ANC data
        controller.getAdaptiveANCData(usingDevice, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //The result is delivered via the BTRcspEventCallback#onVoiceFunctionChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                controller.removeBTRcspEventCallback(eventCallback);
            }
        });
    }

    public void setAdaptiveANCData() {
        if (!isSupportAdaptiveANC()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return; //Device not initialized
        //Get cached adaptive ANC state info
        AdaptiveData adaptiveData = deviceInfo.getAdaptiveData();
        if (null == adaptiveData) { //Can be obtained through the RCSPController#getAdaptiveANCData interface
            adaptiveData = new AdaptiveData();
        }
        //Invert the switch state
        adaptiveData.setOn(!adaptiveData.isOn());
        //Run the interface to set adaptive ANC parameters
        controller.setAdaptiveANCData(usingDevice, adaptiveData, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation result
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
            }
        });
    }

    public void startAdaptiveANCCheck() {
        if (!isSupportAdaptiveANC()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        //Run the interface to start the adaptive ANC algorithm detection flow
        controller.startAdaptiveANC(usingDevice, new OnAdaptiveANCListener() {
            @Override
            public void onStart() {
                //Callback: detection flow started
            }

            @Override
            public void onFinish(int code) {
                //Callback: detection flow ended
                //code --- result code
            }
        });
    }

    /// Smart no-pick

    public boolean isSupportSmartNoPick() {
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        return controller.isSupportSmartNoPick(usingDevice);
    }


    public void getSmartNoPick() {
        if(!isSupportSmartNoPick()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return; //Device not initialized
        boolean isForceRead = true; //Whether to force a read
        SmartNoPick smartNoPick = deviceInfo.getSmartNoPick();
        if (!isForceRead && smartNoPick != null) return; //Cached info already exists
        final BTRcspEventCallback eventCallback = new BTRcspEventCallback() {
            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                if (null == device || null == voiceFunc) return;
                if (voiceFunc instanceof SmartNoPick) {
                    //Call back smart no-pick info
                    controller.removeBTRcspEventCallback(this);
                }
            }
        };
        //Register the RCSP event listener
        controller.addBTRcspEventCallback(eventCallback);
        //Run the interface to get smart no-pick info
        controller.getSmartNoPick(usingDevice, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //The result is delivered via the BTRcspEventCallback#onVoiceFunctionChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                controller.removeBTRcspEventCallback(eventCallback);
            }
        });
    }


    public void setSmartNoPickParam() {
        if(!isSupportSmartNoPick()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return; //Device not initialized
        //Get cached smart no-pick info
        SmartNoPick smartNoPick = deviceInfo.getSmartNoPick();
        if (null == smartNoPick) { //Can be obtained through the RCSPController#getSmartNoPick interface
            smartNoPick = new SmartNoPick();
        }
        //Invert the switch state
        //More attributes are listed in the documentation
        smartNoPick.setOn(!smartNoPick.isOn());
        final BTRcspEventCallback eventCallback = new BTRcspEventCallback() {
            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                if (null == device || null == voiceFunc) return;
                if (voiceFunc instanceof SmartNoPick) {
                    //Call back smart no-pick info
                    controller.removeBTRcspEventCallback(this);
                }
            }
        };
        //Register the RCSP event listener
        controller.addBTRcspEventCallback(eventCallback);
        //Run the interface to set smart no-pick parameters
        controller.setSmartNoPickParam(usingDevice, smartNoPick, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //The result is delivered via the BTRcspEventCallback#onVoiceFunctionChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                controller.removeBTRcspEventCallback(eventCallback);
            }
        });
    }

    /// Scene noise reduction

    public boolean isSupportSceneDenoising(){
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        return controller.isSupportSceneDenoising(usingDevice);
    }

    public void getSceneDenoising(){
        if(!isSupportSceneDenoising()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return; //Device not initialized
        boolean isForceRead = true; //Whether to force a read
        SceneDenoising sceneDenoising = deviceInfo.getSceneDenoising();
        if (!isForceRead && sceneDenoising != null) return; //Cached info already exists
        final BTRcspEventCallback eventCallback = new BTRcspEventCallback() {
            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                if (null == device || null == voiceFunc) return;
                if (voiceFunc instanceof SceneDenoising) {
                    //Call back scene noise-reduction info
                    controller.removeBTRcspEventCallback(this);
                }
            }
        };
        //Register the RCSP event listener
        controller.addBTRcspEventCallback(eventCallback);
        //Run the interface to get scene noise-reduction info
        controller.getSceneDenoising(usingDevice, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //The result is delivered via the BTRcspEventCallback#onVoiceFunctionChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                controller.removeBTRcspEventCallback(eventCallback);
            }
        });
    }

    public void setSceneDenoising() {
        if(!isSupportSceneDenoising()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return; //Device not initialized
        //Get cached scene noise-reduction info
        SceneDenoising sceneDenoising = deviceInfo.getSceneDenoising();
        if (null == sceneDenoising) { //Can be obtained through the RCSPController#getSceneDenoising interface
            sceneDenoising = new SceneDenoising();
        }
        //Set smart mode
        sceneDenoising.setMode(SceneDenoising.MODE_SMART);
        final BTRcspEventCallback eventCallback = new BTRcspEventCallback() {
            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                if (null == device || null == voiceFunc) return;
                if (voiceFunc instanceof SceneDenoising) {
                    //Call back scene noise-reduction info
                    controller.removeBTRcspEventCallback(this);
                }
            }
        };
        //Register the RCSP event listener
        controller.addBTRcspEventCallback(eventCallback);
        //Run the interface to set scene noise-reduction parameters
        controller.setSceneDenoising(usingDevice, sceneDenoising, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //The result is delivered via the BTRcspEventCallback#onVoiceFunctionChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                controller.removeBTRcspEventCallback(eventCallback);
            }
        });
    }

    /// Wind-noise monitoring

    public boolean isSupportWindNoiseDetection(){
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        return controller.isSupportWindNoiseDetection(usingDevice);
    }

    public void getWindNoiseDetection(){
        if(!isSupportWindNoiseDetection()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return; //Device not initialized
        boolean isForceRead = true; //Whether to force a read
        WindNoiseDetection windNoiseDetection = deviceInfo.getWindNoiseDetection();
        if (!isForceRead && windNoiseDetection != null) return; //Cached info already exists
        final BTRcspEventCallback eventCallback = new BTRcspEventCallback() {
            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                if (null == device || null == voiceFunc) return;
                if (voiceFunc instanceof WindNoiseDetection) {
                    //Call back wind-noise monitoring info
                    controller.removeBTRcspEventCallback(this);
                }
            }
        };
        //Register the RCSP event listener
        controller.addBTRcspEventCallback(eventCallback);
        //Run the interface to get wind-noise monitoring info
        controller.getWindNoiseDetection(usingDevice, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //The result is delivered via the BTRcspEventCallback#onVoiceFunctionChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                controller.removeBTRcspEventCallback(eventCallback);
            }
        });
    }

    public void setWindNoiseDetection() {
        if(!isSupportWindNoiseDetection()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return; //Device not initialized
        //Get cached wind-noise monitoring info
        WindNoiseDetection windNoiseDetection = deviceInfo.getWindNoiseDetection();
        if (null == windNoiseDetection) { //Can be obtained through the RCSPController#getWindNoiseDetection interface
            windNoiseDetection = new WindNoiseDetection();
        }
        //Invert the switch state
        windNoiseDetection.setOn(!windNoiseDetection.isOn());
        final BTRcspEventCallback eventCallback = new BTRcspEventCallback() {
            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                if (null == device || null == voiceFunc) return;
                if (voiceFunc instanceof WindNoiseDetection) {
                    //Call back wind-noise monitoring info
                    controller.removeBTRcspEventCallback(this);
                }
            }
        };
        //Register the RCSP event listener
        controller.addBTRcspEventCallback(eventCallback);
        //Run the interface to set wind-noise monitoring parameters
        controller.setWindNoiseDetection(usingDevice, windNoiseDetection, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //The result is delivered via the BTRcspEventCallback#onVoiceFunctionChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                controller.removeBTRcspEventCallback(eventCallback);
            }
        });
    }

    /// Voice enhancement

    public boolean isSupportVocalBooster(){
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return false;
        return controller.isSupportVocalBooster(usingDevice);
    }

    public void getVocalBooster(){
        if(!isSupportVocalBooster()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return; //Device not initialized
        boolean isForceRead = true; //Whether to force a read
        VocalBooster vocalBooster = deviceInfo.getVocalBooster();
        if (!isForceRead && vocalBooster != null) return; //Cached info already exists
        final BTRcspEventCallback eventCallback = new BTRcspEventCallback() {
            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                if (null == device || null == voiceFunc) return;
                if (voiceFunc instanceof VocalBooster) {
                    //Call back voice enhancement info
                    controller.removeBTRcspEventCallback(this);
                }
            }
        };
        //Register the RCSP event listener
        controller.addBTRcspEventCallback(eventCallback);
        //Run the interface to get voice enhancement info
        controller.getVocalBooster(usingDevice, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //The result is delivered via the BTRcspEventCallback#onVoiceFunctionChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                controller.removeBTRcspEventCallback(eventCallback);
            }
        });
    }

    public void setVocalBooster() {
        if(!isSupportVocalBooster()) return;
        //Get the RCSPController object
        final RCSPController controller = RCSPController.getInstance();
        //Get the currently operated device
        BluetoothDevice usingDevice = controller.getUsingDevice();
        if (null == usingDevice) return;
        DeviceInfo deviceInfo = controller.getDeviceInfo(usingDevice);
        if (null == deviceInfo) return; //Device not initialized
        //Get cached voice enhancement info
        VocalBooster vocalBooster = deviceInfo.getVocalBooster();
        if (null == vocalBooster) { //Can be obtained through the RCSPController#getVocalBooster interface
            vocalBooster = new VocalBooster();
        }
        //Invert the switch state
        vocalBooster.setOn(!vocalBooster.isOn());
        final BTRcspEventCallback eventCallback = new BTRcspEventCallback() {
            @Override
            public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
                if (null == device || null == voiceFunc) return;
                if (voiceFunc instanceof VocalBooster) {
                    //Call back voice enhancement info
                    controller.removeBTRcspEventCallback(this);
                }
            }
        };
        //Register the RCSP event listener
        controller.addBTRcspEventCallback(eventCallback);
        //Run the interface to set voice enhancement parameters
        controller.setVocalBooster(usingDevice, vocalBooster, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {
                //Callback: operation succeeded
                //The result is delivered via the BTRcspEventCallback#onVoiceFunctionChange callback
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                //Callback: operation failed
                controller.removeBTRcspEventCallback(eventCallback);
            }
        });
    }
}
