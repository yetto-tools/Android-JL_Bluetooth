package com.jieli.btsmart.tool.location;

import android.bluetooth.BluetoothDevice;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.amap.api.location.AMapLocation;
import com.amap.api.location.AMapLocationClient;
import com.amap.api.location.AMapLocationClientOption;
import com.amap.api.location.AMapLocationListener;
import com.amap.api.services.core.LatLonPoint;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.GeocodeSearch;
import com.amap.api.services.geocoder.RegeocodeQuery;
import com.amap.api.services.geocoder.RegeocodeResult;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.response.ADVInfoResponse;
import com.jieli.bluetooth.constant.DeviceFlag;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.tool.DeviceAddrManager;
import com.jieli.bluetooth.tool.DeviceStatusManager;
import com.jieli.bluetooth.utils.BluetoothUtil;
import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.MainApplication;
import com.jieli.btsmart.tool.bluetooth.rcsp.DeviceOpHandler;
import com.jieli.btsmart.util.AppUtil;
import com.jieli.component.utils.SystemUtil;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Location helper class
 *
 * <p>
 * Uses the AMap location SDK
 * </p>
 *
 * @author zqjasonZhong
 * @since 2020/7/8
 */
public class LocationHelper {
    private final static String TAG = LocationHelper.class.getSimpleName();
    private volatile static LocationHelper instance;
    private final AMapLocationClient mLocationClient;
    private AMapLocation mAMapLocation;
    private final RCSPController mRCSPController;
    private final GeocodeSearch mGeocodeSearch;
    private final DeviceAddrManager mDeviceAddrManager;
    private BluetoothDevice needUpdateGpsDev;
    private boolean isStopLocation;
    private ScreenEventReceiver mReceiver;

    private final Set<OnLocationInfoListener> mListeners = new HashSet<>();
    private final static int UPDATE_DEVICE_LOCATION_INFO_INTERVAL = 30 * 1000;
    private final static int MSG_UPDATE_DEVICE_LOCATION = 6984;
    private final Handler mHandler = new Handler(Looper.getMainLooper(), new Handler.Callback() {
        @Override
        public boolean handleMessage(@NonNull Message msg) {
            if (MSG_UPDATE_DEVICE_LOCATION == msg.what) {
                if (!mRCSPController.isDeviceConnected() && !isStopLocation) return false;
                final List<BluetoothDevice> deviceList = getDeviceListWithSearchFunc();
                if (null != mAMapLocation && (mAMapLocation.getLatitude() != 0 && mAMapLocation.getLongitude() != 0)) { //Update location info

                    for (BluetoothDevice device : deviceList) {
                        long currentTime = System.currentTimeMillis();
                        ADVInfoResponse advInfo = DeviceStatusManager.getInstance().getAdvInfo(device);
                        boolean isChangeGps;
                        if (advInfo != null) {
                            if (advInfo.getLeftDeviceQuantity() > 0 && advInfo.getRightDeviceQuantity() > 0) { //TWS device connected
                                isChangeGps = mDeviceAddrManager.updateHistoryBtDeviceInfo(device, DeviceFlag.DEVICE_FLAG_MAIN,
                                        mAMapLocation.getLatitude(), mAMapLocation.getLongitude(), currentTime);
                                mDeviceAddrManager.updateHistoryBtDeviceInfo(device, DeviceFlag.DEVICE_FLAG_SUB,
                                        mAMapLocation.getLatitude(), mAMapLocation.getLongitude(), currentTime);
                                callbackUpdateGps(device, isChangeGps);
                                continue;
                            } else if (advInfo.getLeftDeviceQuantity() == 0 && advInfo.getRightDeviceQuantity() > 0) { //Only the right device is connected
                                isChangeGps = mDeviceAddrManager.updateHistoryBtDeviceInfo(device, DeviceFlag.DEVICE_FLAG_SUB,
                                        mAMapLocation.getLatitude(), mAMapLocation.getLongitude(), currentTime);
                                callbackUpdateGps(device, isChangeGps);
                                continue;
                            }
                        }
                        isChangeGps = mDeviceAddrManager.updateHistoryBtDeviceInfo(device, DeviceFlag.DEVICE_FLAG_MAIN,
                                mAMapLocation.getLatitude(), mAMapLocation.getLongitude(), currentTime);
                        callbackUpdateGps(device, isChangeGps);
                    }
                } else if (needUpdateGpsDev != null) {
                    setNeedUpdateGpsDev(null);
                }
                if (!deviceList.isEmpty()) { //The device list that supports find-device is not empty; continue updating device locations
                    mHandler.sendEmptyMessageDelayed(MSG_UPDATE_DEVICE_LOCATION, UPDATE_DEVICE_LOCATION_INFO_INTERVAL);
                }
            }
            return false;
        }
    });

    private LocationHelper(Context context) throws Exception {
        SystemUtil.checkNotNull(context);
        mLocationClient = new AMapLocationClient(context);
        if (!RCSPController.isInit())
            throw new RuntimeException("RCSPController has not been initialized yet.");
        mRCSPController = RCSPController.getInstance();
        AMapLocationClientOption locationClientOption = new AMapLocationClientOption();
        //Set high-accuracy location mode
        locationClientOption.setLocationMode(AMapLocationClientOption.AMapLocationMode.Hight_Accuracy);
        //Set the location interval
        locationClientOption.setInterval(5000);
        //Set the location listener
        mLocationClient.setLocationListener(mMapLocationListener);
        //Set the location options
        mLocationClient.setLocationOption(locationClientOption);
        //After setting the scene mode, it is best to call stop once and then start to make sure the scene mode takes effect
        JL_Log.i(TAG, "init", "clazz : " + this);
        mGeocodeSearch = new GeocodeSearch(AppUtil.getContext());
        /**
         * Geocoding query callback
         */
        GeocodeSearch.OnGeocodeSearchListener onGeocodeSearchListener = new GeocodeSearch.OnGeocodeSearchListener() {
            /**
             * Reverse geocoding callback
             */
            @Override
            public void onRegeocodeSearched(RegeocodeResult regeocodeResult, int rCode) {
                notifyRegeocodeSearched(regeocodeResult, rCode);
            }

            /**
             * Geocoding query callback
             */
            @Override
            public void onGeocodeSearched(GeocodeResult geocodeResult, int rCode) {
                notifyGeocodeSearched(geocodeResult, rCode);
            }
        };
        mGeocodeSearch.setOnGeocodeSearchListener(onGeocodeSearchListener);

        mRCSPController.addBTRcspEventCallback(mBTRcspEventCallback);

        mDeviceAddrManager = DeviceAddrManager.getInstance();
        registerReceiver();
        stopLocation();
        checkDeviceState();
    }

    public static boolean isInit() {
        return instance != null;
    }

    public static LocationHelper getInstance() {
        if (null == instance) {
            synchronized (LocationHelper.class) {
                if (null == instance) {
                    try {
                        instance = new LocationHelper(AppUtil.getContext());
                    } catch (Exception e) {
                        JL_Log.e(TAG, "getInstance", "Exception : " + e.getMessage());
                    }
                }
            }
        }
        return instance;
    }

    public void registerOnLocationInfoListener(OnLocationInfoListener listener) {
        if (null == listener) return;
        mListeners.add(listener);
        if (mAMapLocation != null) {
            listener.onLocationInfoChange(mAMapLocation, null);
        }
    }

    public void unregisterOnLocationInfoListener(OnLocationInfoListener listener) {
        if (null == listener) return;
        mListeners.remove(listener);
    }

    public void setLocationClientOption(AMapLocationClientOption option) {
        if (null == option) return;
        mLocationClient.setLocationOption(option);
    }

    public AMapLocationClient getLocationClient() {
        return mLocationClient;
    }

    public AMapLocation getLocationInfo() {
        return mAMapLocation;
    }

    public boolean isStartLocation() {
        return mLocationClient.isStarted();
    }

    public void startLocation() {
        // This method issues a location request at a fixed interval; to reduce battery and network usage,
        // Set an appropriate location interval (minimum 2000 ms), and call stopLocation() at a suitable time to cancel the location request
        // After location ends, call onDestroy() at an appropriate point in the lifecycle
        // For a single location request, whether it succeeds or not, there is no need to call stopLocation() to remove the request; the location SDK removes it internally
        final boolean isStartLocation = isStartLocation();
        JL_Log.d(TAG, "startLocation", "isStartLocation : " + isStartLocation);
        if (isStartLocation) {
            stopLocation();
        }
        isStopLocation = false;
        mLocationClient.startLocation();
    }

    public void stopLocation() {
        mHandler.removeMessages(MSG_UPDATE_DEVICE_LOCATION);
        isStopLocation = true;
        mLocationClient.stopLocation();
        JL_Log.d(TAG, "stopLocation", "");
    }

    public void getFromLocation(double latitude, double longitude, int radius) {
        mGeocodeSearch.getFromLocationAsyn(new RegeocodeQuery(new LatLonPoint(latitude, longitude), radius, GeocodeSearch.AMAP));
    }

    public void destroy() {
        JL_Log.i(TAG, "destroy", "clazz : " + this);
        setNeedUpdateGpsDev(null);
        unregisterReceiver();
        mLocationClient.unRegisterLocationListener(mMapLocationListener);
        stopLocation();
        mLocationClient.onDestroy();
        mListeners.clear();
        mHandler.removeCallbacksAndMessages(null);
        mGeocodeSearch.setOnGeocodeSearchListener(null);
        mRCSPController.removeBTRcspEventCallback(mBTRcspEventCallback);
        mAMapLocation = null;
        instance = null;
    }

    //Get the list of devices that support find-device
    private List<BluetoothDevice> getDeviceListWithSearchFunc() {
        List<BluetoothDevice> devices = new ArrayList<>();
        if (!mRCSPController.isDeviceConnected()) return devices;
        List<BluetoothDevice> deviceList = mRCSPController.getConnectedDeviceList();
        for (BluetoothDevice device : deviceList) {
            DeviceInfo deviceInfo = mRCSPController.getDeviceInfo(device);
            if (null == deviceInfo) continue;
            if (deviceInfo.isSupportSearchDevice()) {
                devices.add(device);
            }
        }
        return devices;
    }

    private void notifyLocationInfoChange(final AMapLocation location, final BluetoothDevice device) {
        if (location != null && !mListeners.isEmpty()) {
            mHandler.post(() -> {
                for (OnLocationInfoListener listener : new HashSet<>(mListeners)) {
                    listener.onLocationInfoChange(location, device);
                }
            });
        }
    }

    private void notifyRegeocodeSearched(final RegeocodeResult regeocodeResult, final int rCode) {
        if (regeocodeResult != null && !mListeners.isEmpty()) {
            mHandler.post(() -> {
                for (OnLocationInfoListener listener : new HashSet<>(mListeners)) {
                    listener.onRegeocodeSearched(regeocodeResult, rCode);
                }
            });
        }
    }

    private void notifyGeocodeSearched(final GeocodeResult geocodeResult, final int rCode) {
        if (geocodeResult != null && !mListeners.isEmpty()) {
            mHandler.post(() -> {
                for (OnLocationInfoListener listener : new HashSet<>(mListeners)) {
                    listener.onGeocodeSearched(geocodeResult, rCode);
                }
            });
        }
    }

    private void setNeedUpdateGpsDev(BluetoothDevice dev) {
        needUpdateGpsDev = dev;
    }

    private void callbackUpdateGps(BluetoothDevice device, boolean isChangeGps) {
        if (isChangeGps) {
            if (BluetoothUtil.deviceEquals(device, needUpdateGpsDev)) {
                setNeedUpdateGpsDev(null);
            }
            notifyLocationInfoChange(mAMapLocation, device);
        }
    }

    private void checkDeviceState() {
        final List<BluetoothDevice> deviceList = getDeviceListWithSearchFunc();
        JL_Log.d(TAG, "checkDeviceState", "deviceList : " + deviceList.size());
        if (!deviceList.isEmpty()) {
            startLocation();
        } else {
            stopLocation();
        }
    }

    private void registerReceiver() {
        if (mReceiver == null) {
            IntentFilter intentFilter = new IntentFilter(Intent.ACTION_SCREEN_ON);
            intentFilter.addAction(Intent.ACTION_SCREEN_OFF);
            intentFilter.addAction(Intent.ACTION_USER_PRESENT);
            mReceiver = new ScreenEventReceiver();
            ContextCompat.registerReceiver(MainApplication.getApplication(), mReceiver, intentFilter, ContextCompat.RECEIVER_EXPORTED);
        }
    }

    private void unregisterReceiver() {
        if (mReceiver != null) {
            MainApplication.getApplication().unregisterReceiver(mReceiver);
            mReceiver = null;
        }
    }

    private final AMapLocationListener mMapLocationListener = new AMapLocationListener() {
        @Override
        public void onLocationChanged(AMapLocation aMapLocation) {
            if (null == aMapLocation) return;
            if (aMapLocation.getErrorCode() == 0) {
                JL_Log.v(TAG, "onLocationChanged", aMapLocation.toStr());
                mAMapLocation = aMapLocation;
                notifyLocationInfoChange(aMapLocation, null);

                if (mRCSPController.isDeviceConnected() && !isStopLocation &&
                        (!mHandler.hasMessages(MSG_UPDATE_DEVICE_LOCATION) || needUpdateGpsDev != null)) {
                    mHandler.sendEmptyMessage(MSG_UPDATE_DEVICE_LOCATION);
                }
            } else {
                JL_Log.i(TAG, "onLocationChanged", "location Error, ErrCode: " + aMapLocation.getErrorCode()
                        + ", errInfo : " + aMapLocation.getErrorInfo());
            }
        }
    };

    private final BTRcspEventCallback mBTRcspEventCallback = new BTRcspEventCallback() {
        @Override
        public void onConnection(BluetoothDevice device, int status) {
            if (DeviceOpHandler.getInstance().isReconnecting()) return;
            if (device != null && status != StateCode.CONNECTION_CONNECTING) {
                setNeedUpdateGpsDev(device);
                checkDeviceState();
            }
        }

        @Override
        public void onTwsStatusChange(BluetoothDevice device, boolean isTwsConnected) {
            setNeedUpdateGpsDev(device);
            mHandler.removeMessages(MSG_UPDATE_DEVICE_LOCATION);
        }
    };

    private class ScreenEventReceiver extends BroadcastReceiver {

        @Override
        public void onReceive(Context context, Intent intent) {
            if (null == intent || null == intent.getAction()) return;
            switch (intent.getAction()) {
                case Intent.ACTION_SCREEN_OFF: //Screen off
                    stopLocation();
                    break;
                case Intent.ACTION_SCREEN_ON:  //Screen on
                    checkDeviceState();
                    break;
            }
        }
    }
}
