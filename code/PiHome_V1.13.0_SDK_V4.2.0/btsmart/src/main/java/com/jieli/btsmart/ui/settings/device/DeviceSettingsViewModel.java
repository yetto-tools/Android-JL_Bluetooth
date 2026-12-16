package com.jieli.btsmart.ui.settings.device;

import android.bluetooth.BluetoothDevice;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.jieli.bluetooth.bean.BleScanMessage;
import com.jieli.bluetooth.bean.base.BaseError;
import com.jieli.bluetooth.bean.base.VoiceMode;
import com.jieli.bluetooth.bean.charging_case.ChargingCaseInfo;
import com.jieli.bluetooth.bean.configuration.DeviceConfiguration;
import com.jieli.bluetooth.bean.configuration.DongleConfiguration;
import com.jieli.bluetooth.bean.configuration.SoundBoxConfiguration;
import com.jieli.bluetooth.bean.configuration.TwsHeadsetConfiguration;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.device.double_connect.ConnectedBtInfo;
import com.jieli.bluetooth.bean.device.double_connect.DeviceBtInfo;
import com.jieli.bluetooth.bean.device.double_connect.DoubleConnectionState;
import com.jieli.bluetooth.bean.device.voice.AdaptiveData;
import com.jieli.bluetooth.bean.device.voice.SceneDenoising;
import com.jieli.bluetooth.bean.device.voice.SmartNoPick;
import com.jieli.bluetooth.bean.device.voice.VocalBooster;
import com.jieli.bluetooth.bean.device.voice.VoiceFunc;
import com.jieli.bluetooth.bean.device.voice.WindNoiseDetection;
import com.jieli.bluetooth.bean.response.ADVInfoResponse;
import com.jieli.bluetooth.bean.settings.v0.SettingFunction;
import com.jieli.bluetooth.constant.AttrAndFunCode;
import com.jieli.bluetooth.constant.Command;
import com.jieli.bluetooth.constant.ErrorCode;
import com.jieli.bluetooth.constant.JLChipFlag;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.rcsp.charging_case.ChargingCaseOpImpl;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnAdaptiveANCListener;
import com.jieli.bluetooth.interfaces.rcsp.callback.OnRcspActionCallback;
import com.jieli.bluetooth.interfaces.rcsp.charging_case.OnChargingCaseListener;
import com.jieli.bluetooth.utils.BluetoothUtil;
import com.jieli.bluetooth.utils.CHexConver;
import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.R;
import com.jieli.btsmart.constant.SConstant;
import com.jieli.btsmart.data.model.basic.OpResult;
import com.jieli.btsmart.data.model.basic.StateResult;
import com.jieli.btsmart.data.model.device.DeviceSettings;
import com.jieli.btsmart.tool.configure.ConfigureKit;
import com.jieli.btsmart.tool.configure.DoubleConnectionSp;
import com.jieli.btsmart.tool.product.ProductCacheManager;
import com.jieli.btsmart.ui.widget.DevicePopDialog.DevicePopDialogFilter;
import com.jieli.btsmart.util.AppUtil;
import com.jieli.btsmart.util.NetworkStateHelper;
import com.jieli.btsmart.util.UIHelper;
import com.jieli.btsmart.viewmodel.base.BtBasicVM;
import com.jieli.jl_http.bean.ProductModel;

import java.util.List;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Device settings logic implementation
 * @since 2023/8/25
 */
public class DeviceSettingsViewModel extends BtBasicVM {

    private static final int ANC_SETTING_TIMEOUT = 20 * 1000; //ANC adaptive timeout - 20 s

    private static final int SMART_NO_PICK_TIMEOUT = 12 * 1000;

    /**
     * Timeout message for starting the adaptive noise-cancellation flow
     */
    private static final int MSG_START_ADAPTIVE_ANC_FLOW_TIMEOUT = 0x0101;
    /**
     * Timeout message for enabling smart no-pick
     */
    private static final int MSG_OPEN_SMART_NO_PICK_TIMEOUT = 0x0102;

    /**
     * Update JSON behavior
     */
    public static final int ACTION_UPDATE_JSON = 1;
    /**
     * Smart no-pick enabled successfully
     */
    public static final int ACTION_OPEN_SMART_NO_PICK_SUCCESS = 2;


    /**
     * Sync device config
     */
    public static final int OP_SYNC_DEVICE_SETTINGS = 1;
    /**
     * Change device name
     */
    public static final int OP_CHANGE_DEVICE_NAME = 2;
    /**
     * Modify device feature
     */
    public static final int OP_CHANGE_DEVICE_FUNCTION = 3;
    /**
     * Get noise-reduction mode list
     */
    public static final int OP_GET_VOICE_MODE_LIST = 4;
    /**
     * Get current noise-reduction mode
     */
    public static final int OP_GET_CURRENT_VOICE_MODE = 5;
    /**
     * Set current noise-reduction mode
     */
    public static final int OP_SET_CURRENT_VOICE_MODE = 6;
    /**
     * Get adaptive noise-reduction data
     */
    public static final int OP_GET_ADAPTIVE_ANC_DATA = 7;
    /**
     * Set adaptive noise-reduction data
     */
    public static final int OP_SET_ADAPTIVE_ANC_DATA = 8;
    /**
     * Start adaptive noise-reduction flow
     */
    public static final int OP_START_ADAPTIVE_ANC_FLOW = 9;
    /**
     * Get smart no-pick parameters
     */
    public static final int OP_GET_SMART_NO_PICK = 10;
    /**
     * Set smart no-pick parameters
     */
    public static final int OP_SET_SMART_NO_PICK = 11;
    /**
     * Get scene noise-reduction parameters
     */
    public static final int OP_GET_SCENE_DENOISING = 12;
    /**
     * Set scene noise-reduction parameters
     */
    public static final int OP_SET_SCENE_DENOISING = 13;
    /**
     * Get wind-noise detection parameters
     */
    public static final int OP_GET_WIND_NOISE_DETECTION = 14;
    /**
     * Set wind-noise detection parameters
     */
    public static final int OP_SET_WIND_NOISE_DETECTION = 15;
    /**
     * Get voice enhancement parameters
     */
    public static final int OP_GET_VOCAL_BOOSTER = 16;
    /**
     * Set voice enhancement parameters
     */
    public static final int OP_SET_VOCAL_BOOSTER = 17;
    /**
     * Get dual-connection state
     */
    public static final int OP_GET_DUAL_CONNECTION_STATE = 18;
    /**
     * Set dual-connection state
     */
    public static final int OP_SET_DUAL_CONNECTION_STATE = 19;
    /**
     * Get info of connected devices
     */
    public static final int OP_GET_CONNECTED_BT_INFO = 20;

    /**
     * Target device
     */
    @NonNull
    public final BluetoothDevice mDevice;
    /**
     * Network helper
     */
    private final NetworkStateHelper mNetworkStateHelper = NetworkStateHelper.getInstance();
    /**
     * Product cache manager class
     */
    private final ProductCacheManager mProductCacheManager = ProductCacheManager.getInstance();

    /**
     * Network state callback
     */
    public final MutableLiveData<Boolean> mNetworkStateMLD = new MutableLiveData<>();
    /**
     * Behavior event callback
     */
    public final MutableLiveData<Integer> mActionEventMLD = new MutableLiveData<>();
    /**
     * Operation result callback
     */
    public final MutableLiveData<OpResult<Object>> mOpResultMLD = new MutableLiveData<>();
    /**
     * Device info callback
     */
    public final MutableLiveData<ADVInfoResponse> mDeviceSettingInfoMLD = new MutableLiveData<>();
    /**
     * Noise-reduction mode list callback
     */
    public final MutableLiveData<List<VoiceMode>> mVoiceModeListMLD = new MutableLiveData<>();
    /**
     * Current noise-reduction mode callback
     */
    public final MutableLiveData<VoiceMode> mCurrentVoiceModeMLD = new MutableLiveData<>();
    /**
     * Sound feature callback
     */
    public final MutableLiveData<VoiceFunc> mVoiceFunctionMLD = new MutableLiveData<>();
    /**
     * Flow state callback
     */
    public final MutableLiveData<StateResult<Boolean>> mFlowStateMLD = new MutableLiveData<>();
    /**
     * Dual-connection state callback
     */
    public final MutableLiveData<DoubleConnectionState> mDualConnectionStateMLD = new MutableLiveData<>();
    /**
     * Connected-device info callback
     */
    public final MutableLiveData<ConnectedBtInfo> mConnectedBtInfoMLD = new MutableLiveData<>();
    /**
     *
     */
    public final MutableLiveData<Integer> mChargingCaseInitMLD = new MutableLiveData<>();
    /**
     * Color-screen charging case operation class
     */
    private ChargingCaseOpImpl mChargingCaseOp;

    /**
     * UI processing
     */
    private final Handler mUIHandler = new Handler(Looper.getMainLooper(), msg -> {
        switch (msg.what) {
            case MSG_START_ADAPTIVE_ANC_FLOW_TIMEOUT: {
                mFlowStateMLD.postValue(new StateResult<Boolean>(OP_START_ADAPTIVE_ANC_FLOW)
                        .setState(StateResult.STATE_FINISH)
                        .setCode(ErrorCode.SUB_ERR_OPERATION_TIMEOUT)
                        .setMessage(ErrorCode.code2Msg(ErrorCode.SUB_ERR_OPERATION_TIMEOUT)));
                break;
            }
            case MSG_OPEN_SMART_NO_PICK_TIMEOUT: {
                mFlowStateMLD.postValue(new StateResult<Boolean>(OP_SET_SMART_NO_PICK)
                        .setState(StateResult.STATE_FINISH)
                        .setCode(ErrorCode.SUB_ERR_OPERATION_TIMEOUT)
                        .setMessage(ErrorCode.code2Msg(ErrorCode.SUB_ERR_OPERATION_TIMEOUT)));
                break;
            }
        }
        return true;
    });


    public DeviceSettingsViewModel(@NonNull BluetoothDevice device) {
        mDevice = device;
        mNetworkStateHelper.registerListener(mNetworkListener);
        mProductCacheManager.registerListener(mOnUpdateListener);
        mRCSPController.addBTRcspEventCallback(mBTEventCallback);

        mNetworkStateMLD.postValue(mNetworkStateHelper.isNetworkIsAvailable());
        final DeviceInfo deviceInfo = mRCSPController.getDeviceInfo(device);
        if (null != deviceInfo && deviceInfo.getSdkType() == JLChipFlag.JL_COLOR_SCREEN_CHARGING_CASE) {
            //Color-screen charging case
            mChargingCaseOp = ChargingCaseOpImpl.instance(mRCSPController.getRcspOp());
            mChargingCaseOp.addOnChargingCaseListener(mOnChargingCaseListener);
        }
        ADVInfoResponse advInfo = mRCSPController.getADVInfo(device);
        if (null != advInfo) {
            mDeviceSettingInfoMLD.postValue(advInfo);
        }
    }

    @Override
    protected void release() {
        super.release();
        if (null != mChargingCaseOp) {
            mChargingCaseOp.removeOnChargingCaseListener(mOnChargingCaseListener);
        }
        mNetworkStateHelper.unregisterListener(mNetworkListener);
        mProductCacheManager.unregisterListener(mOnUpdateListener);
        mRCSPController.removeBTRcspEventCallback(mBTEventCallback);
    }

    /**
     * Disconnect device
     */
    public void disconnectDevice() {
        if (!isConnectedDevice(mDevice.getAddress())) return;
        DevicePopDialogFilter.getInstance().addIgnoreDevice(mDevice.getAddress());
        mRCSPController.disconnectDevice(mDevice);
    }

    /* ============================================================================= *
     *  Device settings feature implementation
     * ============================================================================= */

    /**
     * Whether device settings are supported
     *
     * @return boolean result
     */
    public boolean isSupportTwsFunction() {
        return UIHelper.isSupportTws(mRCSPController, mDevice) || is707NChargingCase();
    }

    /**
     * Get cached device settings info
     *
     * @return device settings info
     */
    public ADVInfoResponse getDeviceSettingInfo() {
        return mDeviceSettingInfoMLD.getValue();
    }

    /**
     * Sync device settings
     */
    public void syncDeviceSettings() {
        if (!isSupportTwsFunction()) return;
        mRCSPController.getDeviceSettingsInfo(mDevice, 0xffffffff, new OnRcspActionCallback<ADVInfoResponse>() {
            @Override
            public void onSuccess(BluetoothDevice device, ADVInfoResponse message) {
                mOpResultMLD.postValue(new OpResult<>(OP_SYNC_DEVICE_SETTINGS)
                        .setCode(0).setData(message));
                mDeviceSettingInfoMLD.postValue(message);
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                if (null == error) return;
                mOpResultMLD.postValue(new OpResult<>(OP_SYNC_DEVICE_SETTINGS)
                        .setCode(error.getSubCode()).setMessage(error.getMessage()));
            }
        });
    }

    /**
     * Change device name
     *
     * @param name        String device name
     * @param isEffective boolean whether to take effect immediately
     */
    public void changeDeviceName(String name, boolean isEffective) {
        if (TextUtils.isEmpty(name) || !isSupportTwsFunction()) return;
        mRCSPController.configDeviceName(mDevice, name, new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                if (message == null) return;
                if (message == 0) {
                    mOpResultMLD.postValue(new OpResult<>(OP_CHANGE_DEVICE_NAME).setCode(0));
                    if (isEffective) {
                        final ADVInfoResponse info = getDeviceSettingInfo();
                        if (info != null) {
                            info.setDeviceName(name);
                            mDeviceSettingInfoMLD.postValue(info);
                        }
                        mRCSPController.rebootDevice(device, null);
                        return;
                    }
                    syncDeviceSettings();
                    return;
                }
                String msg = getContext().getString(R.string.device_name_failure);
                if (message == StateCode.ADV_SETTINGS_ERROR_DEVICE_NAME_LENGTH_OVER_LIMIT) {
                    msg = getContext().getString(R.string.settings_failed_dev_name_len_over_limit);
                }
                BaseError error = BaseError.buildResponseBadResult(message, Command.CMD_ADV_SETTINGS);
                error.setMessage(msg);
                onError(device, error);
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                if (null == error) return;
                mOpResultMLD.postValue(new OpResult<>(OP_CHANGE_DEVICE_NAME)
                        .setCode(error.getSubCode()).setMessage(error.getMessage()));
            }
        });
    }

    /**
     * Modify device feature
     *
     * @param position int position
     * @param func     int function code
     * @param payload  byte[] payload data
     */
    public void modifyDeviceFunction(int position, int func, byte[] payload) {
        if (null == payload || !isSupportTwsFunction()) return;
        mRCSPController.modifyDeviceSettingsInfo(mDevice, func, payload, new OnRcspActionCallback<Integer>() {
            @Override
            public void onSuccess(BluetoothDevice device, Integer message) {
                if (message == null) return;
                if (message == 0) {
                    mOpResultMLD.postValue(new OpResult<>(OP_CHANGE_DEVICE_FUNCTION).setCode(0).setData(position));
                    syncDeviceSettings();
                    return;
                }
                String msg = getContext().getString(R.string.settings_failed);
                switch (message) {
                    case StateCode.ADV_SETTINGS_ERROR_IN_GAME_MODE:
                        msg = getContext().getString(R.string.settings_failed_by_game_mode);
                        break;
                    case StateCode.ADV_SETTINGS_ERROR_DEVICE_NAME_LENGTH_OVER_LIMIT:
                        msg = getContext().getString(R.string.settings_failed_dev_name_len_over_limit);
                        break;
                    case StateCode.ADV_SETTINGS_ERROR_LED_SETTINGS_FAILED:
                        msg = getContext().getString(R.string.settings_failed_led_settings);
                        break;
                }
                BaseError error = BaseError.buildResponseBadResult(message, Command.CMD_ADV_SETTINGS);
                error.setMessage(msg);
                onError(device, error);
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                if (null == error) return;
                mOpResultMLD.postValue(new OpResult<>(OP_CHANGE_DEVICE_FUNCTION).setCode(error.getSubCode())
                        .setMessage(error.getMessage()));
            }
        });
    }

    /* ============================================================================= *
     *  Noise-reduction feature implementation
     * ============================================================================= */

    /**
     * Whether noise reduction is supported
     *
     * @return boolean result
     */
    public boolean isSupportAnc() {
        final DeviceInfo deviceInfo = getDeviceInfo(mDevice.getAddress());
        if (null == deviceInfo) return false;
        return deviceInfo.isSupportAnc();
    }

    /**
     * Get noise-reduction mode list
     *
     * @return List\<VoiceMode\> noise-reduction mode list
     */
    public List<VoiceMode> getVoiceModeList() {
        final DeviceInfo deviceInfo = getDeviceInfo(mDevice.getAddress());
        if (null == deviceInfo || !deviceInfo.isSupportAnc()) return null;
        return deviceInfo.getVoiceModeList();
    }

    /**
     * Get the current noise-reduction mode
     *
     * @return noise-reduction mode
     */
    public VoiceMode getCurrentVoiceMode() {
        final DeviceInfo deviceInfo = getDeviceInfo(mDevice.getAddress());
        if (null == deviceInfo || !deviceInfo.isSupportAnc()) return null;
        return deviceInfo.getCurrentVoiceMode();
    }

    /**
     * Get the noise-reduction mode switching list
     *
     * @return byte[] mode switching list
     */
    public byte[] getSwitchVoiceModes() {
        final ADVInfoResponse deviceSetting = getDeviceSettingInfo();
        if (null == deviceSetting) return null;
        return deviceSetting.getModes();
    }

    /**
     * Sync noise-reduction mode list
     */
    public void syncVoiceModeList() {
        if (!isSupportAnc()) return;
        mRCSPController.getAllVoiceModes(mDevice, new CustomActionCallback(mOpResultMLD, OP_GET_VOICE_MODE_LIST));
    }

    /**
     * Sync current noise-reduction mode
     */
    public void syncCurrentVoiceMode() {
        if (!isSupportAnc()) return;
        mRCSPController.getCurrentVoiceMode(mDevice, new CustomActionCallback(mOpResultMLD, OP_GET_CURRENT_VOICE_MODE));
    }

    /**
     * Set current noise-reduction mode
     *
     * @param modeID int mode ID
     */
    public void setCurrentVoiceMode(int modeID) {
        if (!isSupportAnc()) return;
        VoiceMode currentVoiceMode = getCurrentVoiceMode();
        if (currentVoiceMode != null && currentVoiceMode.getMode() == modeID) {
            mCurrentVoiceModeMLD.postValue(currentVoiceMode);
            return;
        }
        VoiceMode voiceMode = getCacheVoiceModeByMode(modeID);
        if (voiceMode == null) return;
        mRCSPController.setCurrentVoiceMode(mDevice, voiceMode, new CustomActionCallback(mOpResultMLD, OP_SET_CURRENT_VOICE_MODE));
    }

    /**
     * Sync noise-reduction mode switching list
     */
    public void syncSwitchVoiceModes() {
        mRCSPController.getDeviceSettingsInfo(mDevice, 0x01 << AttrAndFunCode.ADV_TYPE_ANC_MODE_LIST,
                new OnRcspActionCallback<ADVInfoResponse>() {
                    @Override
                    public void onSuccess(BluetoothDevice device, ADVInfoResponse message) {
                        mOpResultMLD.postValue(new OpResult<>(OP_SYNC_DEVICE_SETTINGS)
                                .setCode(0).setData(message));
                        ADVInfoResponse cacheInfo = getDeviceSettingInfo();
                        if (null == cacheInfo) {
                            cacheInfo = message;
                        } else {
                            cacheInfo.setModes(message.getModes());
                        }
                        if (cacheInfo.getModes() == null || cacheInfo.getModes().length == 0) {
                            onError(device, new BaseError(ErrorCode.SUB_ERR_DATA_FORMAT));
                            return;
                        }
                        mDeviceSettingInfoMLD.postValue(cacheInfo);
                    }

                    @Override
                    public void onError(BluetoothDevice device, BaseError error) {
                        if (null == error) return;
                        mOpResultMLD.postValue(new OpResult<>(OP_SYNC_DEVICE_SETTINGS)
                                .setCode(error.getSubCode()).setMessage(error.getMessage()));
                    }
                });
    }

    /**
     * Modify noise-reduction mode switching list
     *
     * @param modes byte[] noise-reduction mode switching list
     */
    public void changeSwitchVoiceModes(byte[] modes) {
        if (modes == null || modes.length < 2) return;
        int value = 0x00;
        for (byte bit : modes) {
            value = value | (0x01 << bit);
        }
        modifyDeviceFunction(0, AttrAndFunCode.ADV_TYPE_ANC_MODE_LIST, CHexConver.intToBigBytes(value));
    }

    /* ============================================================================= *
     *  Adaptive noise-reduction feature implementation
     * ============================================================================= */

    /**
     * Whether adaptive noise reduction is supported
     *
     * @return boolean result
     */
    public boolean isSupportAdaptiveANC() {
        final DeviceInfo deviceInfo = getDeviceInfo(mDevice.getAddress());
        if (null == deviceInfo) return false;
        return deviceInfo.isSupportAdaptiveANC();
    }

    /**
     * Get cached adaptive noise-reduction info
     *
     * @return AdaptiveData adaptive noise-reduction info
     */
    public AdaptiveData getAdaptiveANCData() {
        final DeviceInfo deviceInfo = getDeviceInfo(mDevice.getAddress());
        if (null == deviceInfo || !deviceInfo.isSupportAdaptiveANC()) return null;
        return deviceInfo.getAdaptiveData();
    }

    /**
     * Sync adaptive noise-reduction info
     */
    public void syncAdaptiveANc() {
        if (!isSupportAdaptiveANC()) return;
        mRCSPController.getAdaptiveANCData(mDevice, new CustomActionCallback(mOpResultMLD, OP_GET_ADAPTIVE_ANC_DATA));
    }

    /**
     * Set adaptive noise-reduction info
     *
     * @param data AdaptiveData adaptive noise-reduction info
     */
    public void setAdaptiveANC(AdaptiveData data) {
        if (null == data || !isSupportAdaptiveANC()) return;
        mRCSPController.setAdaptiveANCData(mDevice, data, new CustomActionCallback(mOpResultMLD, OP_SET_ADAPTIVE_ANC_DATA));
    }

    /**
     * Start adaptive noise-reduction flow
     */
    public void startAdaptiveANCCheck() {
        if (!isSupportAdaptiveANC()) return;
        final StateResult<Boolean> stateResult = mFlowStateMLD.getValue();
        if (stateResult != null && stateResult.getState() == StateResult.STATE_WORKING) {
            JL_Log.d(tag, "startAdaptiveANCCheck", "It is working.");
            return;
        }
        mFlowStateMLD.postValue(new StateResult<Boolean>(OP_START_ADAPTIVE_ANC_FLOW)
                .setState(StateResult.STATE_WORKING).setCode(0));
        mRCSPController.startAdaptiveANC(mDevice, new OnAdaptiveANCListener() {
            @Override
            public void onStart() {
                mUIHandler.removeMessages(MSG_START_ADAPTIVE_ANC_FLOW_TIMEOUT);
                mUIHandler.sendEmptyMessageDelayed(MSG_START_ADAPTIVE_ANC_FLOW_TIMEOUT, ANC_SETTING_TIMEOUT);
            }

            @Override
            public void onFinish(int code) {
                mUIHandler.removeMessages(MSG_START_ADAPTIVE_ANC_FLOW_TIMEOUT);
                mFlowStateMLD.postValue(new StateResult<Boolean>(OP_START_ADAPTIVE_ANC_FLOW)
                        .setState(StateResult.STATE_FINISH)
                        .setCode(code)
                        .setMessage(ErrorCode.code2Msg(code)));
            }
        });
    }

    /* ============================================================================= *
     *  Smart no-pick feature implementation
     * ============================================================================= */

    /**
     * Whether smart no-pick is supported
     *
     * @return boolean result
     */
    public boolean isSupportSmartNoPick() {
        return mRCSPController.isSupportSmartNoPick(mDevice);
    }

    /**
     * Get cached smart no-pick info
     *
     * @return SmartNoPick smart no-pick info
     */
    public SmartNoPick getSmartNoPick() {
        final DeviceInfo deviceInfo = getDeviceInfo(mDevice.getAddress());
        if (null == deviceInfo || !deviceInfo.isSupportSmartNoPick()) return null;
        return deviceInfo.getSmartNoPick();
    }

    /**
     * Sync smart no-pick info
     */
    public void syncSmartNoPick() {
        if (!isSupportSmartNoPick()) return;
        mRCSPController.getSmartNoPick(mDevice, new CustomActionCallback(mOpResultMLD, OP_GET_SMART_NO_PICK));
    }

    /**
     * Modify smart no-pick parameters
     *
     * @param param SmartNoPick smart no-pick info
     */
    public void changeSmartNoPick(SmartNoPick param) {
        if (null == param || !isSupportSmartNoPick()) return;
        final StateResult<Boolean> stateResult = mFlowStateMLD.getValue();
        if (stateResult != null && stateResult.getState() == StateResult.STATE_WORKING) {
            JL_Log.d(tag, "changeSmartNoPick", "It is working.");
            return;
        }
        mFlowStateMLD.postValue(new StateResult<Boolean>(OP_SET_SMART_NO_PICK)
                .setState(StateResult.STATE_WORKING).setCode(0));
        mUIHandler.removeMessages(MSG_OPEN_SMART_NO_PICK_TIMEOUT);
        mUIHandler.sendEmptyMessageDelayed(MSG_OPEN_SMART_NO_PICK_TIMEOUT, SMART_NO_PICK_TIMEOUT);
        mRCSPController.setSmartNoPickParam(mDevice, param, new OnRcspActionCallback<Boolean>() {
            @Override
            public void onSuccess(BluetoothDevice device, Boolean message) {

            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                if (null == error) return;
                mUIHandler.removeMessages(MSG_OPEN_SMART_NO_PICK_TIMEOUT);
                mFlowStateMLD.postValue(new StateResult<Boolean>(OP_SET_SMART_NO_PICK)
                        .setState(StateResult.STATE_FINISH)
                        .setCode(error.getSubCode()).setMessage(error.getMessage()));
            }
        });
    }


    /* ============================================================================= *
     *  Scene noise-reduction feature implementation
     * ============================================================================= */

    /**
     * Whether scene noise reduction is supported
     *
     * @return boolean result
     */
    public boolean isSupportSceneDenoising() {
        return mRCSPController.isSupportSceneDenoising(mDevice);
    }

    /**
     * Get scene noise-reduction parameters
     *
     * @return SceneDenoising scene noise-reduction parameters
     */
    public SceneDenoising getSceneDenoising() {
        final DeviceInfo deviceInfo = mRCSPController.getDeviceInfo(mDevice);
        if (null == deviceInfo || !deviceInfo.isSupportSceneDenoising()) return null;
        return deviceInfo.getSceneDenoising();
    }

    /**
     * Sync scene noise-reduction info
     */
    public void syncSceneDenoising() {
        if (!isSupportSceneDenoising()) return;
        mRCSPController.getSceneDenoising(mDevice, new CustomActionCallback(mOpResultMLD, OP_GET_SCENE_DENOISING));
    }

    /**
     * Modify scene noise-reduction parameters
     *
     * @param param SceneDenoising scene noise-reduction parameters
     */
    public void changeSceneDenoising(SceneDenoising param) {
        if (null == param || !isSupportSceneDenoising()) return;
        mRCSPController.setSceneDenoising(mDevice, param, new CustomActionCallback(mOpResultMLD, OP_SET_SCENE_DENOISING));
    }

    /* ============================================================================= *
     *  Wind-noise detection feature implementation
     * ============================================================================= */

    /**
     * Whether wind-noise detection is supported
     *
     * @return boolean result
     */
    public boolean isSupportWindNoiseDetection() {
        return mRCSPController.isSupportWindNoiseDetection(mDevice);
    }

    /**
     * Get cached wind-noise detection parameters
     *
     * @return WindNoiseDetection wind-noise detection parameters
     */
    public WindNoiseDetection getWindNoiseDetection() {
        final DeviceInfo deviceInfo = mRCSPController.getDeviceInfo(mDevice);
        if (null == deviceInfo || !deviceInfo.isSupportWindNoiseDetection()) return null;
        return deviceInfo.getWindNoiseDetection();
    }

    /**
     * Sync wind-noise detection parameters
     */
    public void syncWindNoiseDetection() {
        if (!isSupportWindNoiseDetection()) return;
        mRCSPController.getWindNoiseDetection(mDevice, new CustomActionCallback(mOpResultMLD, OP_GET_WIND_NOISE_DETECTION));
    }

    /**
     * Modify wind-noise detection parameters
     *
     * @param param WindNoiseDetection wind-noise detection parameters
     */
    public void changeWindNoiseDetection(WindNoiseDetection param) {
        if (null == param || !isSupportWindNoiseDetection()) return;
        mRCSPController.setWindNoiseDetection(mDevice, param, new CustomActionCallback(mOpResultMLD, OP_SET_WIND_NOISE_DETECTION));
    }


    /* ============================================================================= *
     *  Voice enhancement feature implementation
     * ============================================================================= */

    /**
     * Whether voice enhancement is supported
     *
     * @return boolean result
     */
    public boolean isSupportVocalBooster() {
        return mRCSPController.isSupportVocalBooster(mDevice);
    }

    /**
     * Get voice enhancement parameters
     *
     * @return VocalBooster voice enhancement parameters
     */
    public VocalBooster getVocalBooster() {
        final DeviceInfo deviceInfo = mRCSPController.getDeviceInfo(mDevice);
        if (null == deviceInfo || !deviceInfo.isSupportVocalBooster()) return null;
        return deviceInfo.getVocalBooster();
    }

    /**
     * Sync voice enhancement parameters
     */
    public void syncVocalBooster() {
        if (!isSupportVocalBooster()) return;
        mRCSPController.getVocalBooster(mDevice, new CustomActionCallback(mOpResultMLD, OP_GET_VOCAL_BOOSTER));
    }

    /**
     * Modify voice enhancement parameters
     *
     * @param param VocalBooster voice enhancement parameters
     */
    public void changeVocalBooster(VocalBooster param) {
        if (null == param || !isSupportVocalBooster()) return;
        mRCSPController.setVocalBooster(mDevice, param, new CustomActionCallback(mOpResultMLD, OP_SET_VOCAL_BOOSTER));
    }

    /* ============================================================================= *
     *  Dual-connection feature implementation
     * ============================================================================= */

    /**
     * Whether dual connection is supported
     *
     * @return boolean result
     */
    public boolean isSupportDoubleConnection() {
        return mRCSPController.isSupportDoubleConnection(mDevice);
    }

    /**
     * Get cached dual-connection state
     *
     * @return DoubleConnectionState dual-connection state
     */
    public DoubleConnectionState getDoubleConnectionState() {
        final DeviceInfo deviceInfo = mRCSPController.getDeviceInfo(mDevice);
        if (null == deviceInfo || !deviceInfo.isSupportDoubleConnection()) return null;
        return deviceInfo.getDoubleConnectionState();
    }

    /**
     * Sync dual-connection state
     */
    public void syncDoubleConnectionState() {
        if (!isSupportDoubleConnection()) return;
        mRCSPController.queryDoubleConnectionState(mDevice, new CustomActionCallback(mOpResultMLD, OP_GET_DUAL_CONNECTION_STATE));
    }

    /**
     * Modify dual-connection state
     *
     * @param state DoubleConnectionState dual-connection state
     */
    public void changeDoubleConnectionState(DoubleConnectionState state) {
        if (null == state || !isSupportDoubleConnection()) return;
        mRCSPController.setDoubleConnectionState(mDevice, state, new CustomActionCallback(mOpResultMLD, OP_SET_DUAL_CONNECTION_STATE));
    }

    /**
     * Get cached connected-device info
     *
     * @return ConnectedBtInfo connected-device info
     */
    public ConnectedBtInfo getConnectedBtInfo() {
        final DeviceInfo deviceInfo = mRCSPController.getDeviceInfo(mDevice);
        if (null == deviceInfo) return null;
        return deviceInfo.getConnectedBtInfo();
    }

    /**
     * Sync connected-device info
     */
    public void syncConnectedBtInfo() {
        if (!isSupportDoubleConnection()) return;
        String mac = getEdrAddress(mDevice);
        DeviceBtInfo deviceBtInfo = DoubleConnectionSp.getInstance().getDeviceBtInfo(mac);
        if (null == deviceBtInfo) {
            String btName = AppUtil.getBtName(getContext());
            deviceBtInfo = new DeviceBtInfo().setBtName(btName);
        }
        mRCSPController.queryConnectedPhoneBtInfo(mDevice, deviceBtInfo, new OnRcspActionCallback<ConnectedBtInfo>() {
            @Override
            public void onSuccess(BluetoothDevice device, ConnectedBtInfo message) {
                JL_Log.d(tag, "getConnectedBtInfo", "onSuccess ---> " + message);
                mOpResultMLD.postValue(new OpResult<>(OP_GET_CONNECTED_BT_INFO)
                        .setCode(0));
                mConnectedBtInfoMLD.postValue(message);
            }

            @Override
            public void onError(BluetoothDevice device, BaseError error) {
                if (null == error) return;
                JL_Log.i(tag, "getConnectedBtInfo", "onError ---> " + error);
                mOpResultMLD.postValue(new OpResult<>(OP_GET_CONNECTED_BT_INFO)
                        .setCode(error.getSubCode()).setMessage(error.getMessage()));
            }
        });
    }

    /* ============================================================================= *
     *  Color-screen charging case feature implementation
     * ============================================================================= */

    public boolean is707NChargingCase() {
        final ChargingCaseInfo info = getChargingCaseInfo();
        return null != info && !info.isJL701N();
    }

    public boolean isSyncWeather() {
        final DeviceSettings settings = getDeviceSettings();
        return null != settings && settings.isSyncWeather();
    }

    public boolean isSyncMessage() {
        final DeviceSettings settings = getDeviceSettings();
        return null != settings && settings.isSyncMessage();
    }

    public void closeSyncMessage() {
        final String mac = getMac();
        if (null == mac) return;
        final DeviceSettings settings = ConfigureKit.getInstance().getDeviceSettings(mac);
        if (null == settings) return;
        settings.setSyncMessage(false);
        settings.setAppPacketNameList(null);
        ConfigureKit.getInstance().saveDeviceSettings(mac, settings);
    }

    public ChargingCaseInfo getChargingCaseInfo() {
        if (null == mChargingCaseOp) return null;
        return mChargingCaseOp.getChargingCaseInfo(mDevice);
    }

    public void changeSyncWeather(boolean isEnable) {
        final String mac = getMac();
        if (null == mac) return;
        final DeviceSettings settings = ConfigureKit.getInstance().getDeviceSettings(mac);
        if (null == settings) return;
        if (settings.isSyncWeather() != isEnable) {
            settings.setSyncWeather(isEnable);
            ConfigureKit.getInstance().saveDeviceSettings(mac, settings);
            getContext().sendBroadcast(new Intent(SConstant.ACTION_DEVICE_SETTINGS_CHANGE));
        }
    }

    /* ============================================================================= *
     *  Auracast feature
     * ============================================================================= */

    /**
     * Whether the Auracast receiver feature is supported
     *
     * @return boolean result
     */
    public boolean isSupportAuracastReceiver() {
        DeviceConfiguration configuration = mRCSPController.getStatusManager().getDeviceConfigure(mDevice);
        if (configuration instanceof TwsHeadsetConfiguration) {
            TwsHeadsetConfiguration twsHeadsetCfg = (TwsHeadsetConfiguration) configuration;
            return twsHeadsetCfg.isSupportAuracast() && twsHeadsetCfg.isSupportAuracastReceiver();
        } else if (configuration instanceof SoundBoxConfiguration) {
            SoundBoxConfiguration soundBoxCfg = (SoundBoxConfiguration) configuration;
            return soundBoxCfg.isSupportAuracast() && soundBoxCfg.isSupportAuracastReceiver();
        } else if (configuration instanceof DongleConfiguration) {
            DongleConfiguration dongleCfg = (DongleConfiguration) configuration;
            return dongleCfg.isSupportAuracast() && dongleCfg.isSupportAuracastReceiver();
        }
        return false;
    }

    /**
     * Whether the Auracast transmitter feature is supported
     *
     * @return boolean result
     */
    public boolean isSupportAuracastTransmitter() {
        DeviceConfiguration configuration = mRCSPController.getStatusManager().getDeviceConfigure(mDevice);
        if (configuration instanceof TwsHeadsetConfiguration) {
            TwsHeadsetConfiguration twsHeadsetCfg = (TwsHeadsetConfiguration) configuration;
            return twsHeadsetCfg.isSupportAuracast() && twsHeadsetCfg.isSupportAuracastTransmitter();
        } else if (configuration instanceof SoundBoxConfiguration) {
            SoundBoxConfiguration soundBoxCfg = (SoundBoxConfiguration) configuration;
            return soundBoxCfg.isSupportAuracast() && soundBoxCfg.isSupportAuracastTransmitter();
        } else if (configuration instanceof DongleConfiguration) {
            DongleConfiguration dongleCfg = (DongleConfiguration) configuration;
            return dongleCfg.isSupportAuracast() && dongleCfg.isSupportAuracastTransmitter();
        }
        return false;
    }


    private String getMac() {
        final DeviceInfo deviceInfo = getDeviceInfo(mDevice.getAddress());
        if (null == deviceInfo) return null;
        final String edrAddr = deviceInfo.getEdrAddr();
        return null == edrAddr ? mDevice.getAddress() : edrAddr;
    }

    private DeviceSettings getDeviceSettings() {
        final String mac = getMac();
        if (null == mac) return null;
        return ConfigureKit.getInstance().getDeviceSettings(mac);
    }

    private VoiceMode getCacheVoiceModeByMode(int modeID) {
        final List<VoiceMode> list = getVoiceModeList();
        if (null == list || list.isEmpty()) return null;
        for (VoiceMode mode : list) {
            if (mode.getMode() == modeID) {
                return mode;
            }
        }
        return null;
    }

    private final NetworkStateHelper.Listener mNetworkListener = (type, available) -> {
        JL_Log.d(tag, "onNetworkStateChange", "type : " + type + ", available : " + available);
        mNetworkStateMLD.postValue(available);
    };

    private final ProductCacheManager.OnUpdateListener mOnUpdateListener = new ProductCacheManager.OnUpdateListener() {
        @Override
        public void onImageUrlUpdate(BleScanMessage bleScanMessage) {

        }

        @Override
        public void onJsonUpdate(BleScanMessage bleScanMessage, String path) {
            if (path.contains(ProductModel.MODEL_PRODUCT_MESSAGE.getValue())) {
                //Update JSON document
                mActionEventMLD.postValue(ACTION_UPDATE_JSON);
            }
        }
    };

    private final BTRcspEventCallback mBTEventCallback = new BTRcspEventCallback() {
        @Override
        public void onCurrentVoiceMode(BluetoothDevice device, VoiceMode voiceMode) {
            if (!BluetoothUtil.deviceEquals(mDevice, device)) return;
            mCurrentVoiceModeMLD.postValue(voiceMode);
        }

        @Override
        public void onVoiceModeList(BluetoothDevice device, List<VoiceMode> voiceModes) {
            if (!BluetoothUtil.deviceEquals(mDevice, device)) return;
            mVoiceModeListMLD.postValue(voiceModes);
        }

        @Override
        public void onDeviceSettingsInfo(BluetoothDevice device, int mask, ADVInfoResponse dataInfo) {
            if (!BluetoothUtil.deviceEquals(mDevice, device)) return;
            if (mask == 0xffffffff) {
                mDeviceSettingInfoMLD.postValue(dataInfo);
            }
        }

        @Override
        public void onVoiceFunctionChange(BluetoothDevice device, VoiceFunc voiceFunc) {
            if (null == voiceFunc || !BluetoothUtil.deviceEquals(mDevice, device)) return;
            if (voiceFunc.getType() == VoiceFunc.FUNC_SMART_NO_PICK) {
                SmartNoPick pick = (SmartNoPick) voiceFunc;
                if (mUIHandler.hasMessages(MSG_OPEN_SMART_NO_PICK_TIMEOUT)) {
                    mUIHandler.removeMessages(MSG_OPEN_SMART_NO_PICK_TIMEOUT);
                    if (pick.isOn()) {
                        mActionEventMLD.postValue(ACTION_OPEN_SMART_NO_PICK_SUCCESS);
                    }
                }
            }
            mVoiceFunctionMLD.postValue(voiceFunc);
        }

        @Override
        public void onDoubleConnectionChange(BluetoothDevice device, DoubleConnectionState state) {
            if (!BluetoothUtil.deviceEquals(mDevice, device)) return;
            JL_Log.d(tag, "onDoubleConnectionChange", "" + state);
            mDualConnectionStateMLD.postValue(state);
        }

        @Override
        public void onConnectedBtInfo(BluetoothDevice device, ConnectedBtInfo info) {
            if (!BluetoothUtil.deviceEquals(mDevice, device)) return;
            mConnectedBtInfoMLD.postValue(info);
        }
    };

    private final OnChargingCaseListener mOnChargingCaseListener = new OnChargingCaseListener() {
        @Override
        public void onInit(BluetoothDevice device, int state) {
            if (!BluetoothUtil.deviceEquals(mDevice, device)) return;
            mChargingCaseInitMLD.postValue(state);
        }

        @Override
        public void onChargingCaseInfoChange(BluetoothDevice device, int func, ChargingCaseInfo info) {

        }

        @Override
        public void onChargingCaseEvent(BluetoothDevice device, SettingFunction function) {

        }
    };

    public static class CustomActionCallback implements OnRcspActionCallback<Boolean> {

        private final MutableLiveData<OpResult<Object>> mOpResultMLD;
        private final int mOp;

        public CustomActionCallback(MutableLiveData<OpResult<Object>> opResultMLD, int op) {
            mOpResultMLD = opResultMLD;
            mOp = op;
        }

        @Override
        public void onSuccess(BluetoothDevice device, Boolean message) {
            mOpResultMLD.postValue(new OpResult<>(mOp).setCode(0));
        }

        @Override
        public void onError(BluetoothDevice device, BaseError error) {
            if (null == error) return;
            mOpResultMLD.postValue(new OpResult<>(mOp)
                    .setCode(error.getSubCode()).setMessage(error.getMessage()));
        }
    }

    public static class Factory implements ViewModelProvider.Factory {
        @NonNull
        private final BluetoothDevice mDevice;

        public Factory(@NonNull BluetoothDevice device) {
            mDevice = device;
        }

        @NonNull
        @Override
        public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
            return (T) new DeviceSettingsViewModel(mDevice);
        }
    }
}
