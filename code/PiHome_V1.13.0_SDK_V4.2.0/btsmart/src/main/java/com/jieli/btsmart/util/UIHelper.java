package com.jieli.btsmart.util;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.net.Uri;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.View;
import android.widget.CompoundButton;
import android.widget.SeekBar;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.jieli.bluetooth.bean.BleScanMessage;
import com.jieli.bluetooth.bean.configuration.DeviceConfiguration;
import com.jieli.bluetooth.bean.configuration.DongleConfiguration;
import com.jieli.bluetooth.bean.configuration.SoundBoxConfiguration;
import com.jieli.bluetooth.bean.configuration.TwsHeadsetConfiguration;
import com.jieli.bluetooth.bean.device.DevBroadcastMsg;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.history.HistoryBluetoothDevice;
import com.jieli.bluetooth.bean.parameter.NotifyAdvInfoParam;
import com.jieli.bluetooth.bean.response.ADVInfoResponse;
import com.jieli.bluetooth.constant.BluetoothConstant;
import com.jieli.bluetooth.constant.JLChipFlag;
import com.jieli.bluetooth.constant.JL_DeviceType;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.tool.DeviceAddrManager;
import com.jieli.bluetooth.tool.DeviceStatusManager;
import com.jieli.bluetooth.utils.BluetoothUtil;
import com.jieli.bluetooth.utils.CommonUtil;
import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.MainApplication;
import com.jieli.btsmart.R;
import com.jieli.btsmart.data.model.search.LocationInfo;
import com.jieli.btsmart.databinding.ItemSettingProgressBinding;
import com.jieli.btsmart.databinding.ItemSettingsBinding;
import com.jieli.btsmart.databinding.ItemSettingsSwitchBinding;
import com.jieli.jl_dialog.Jl_Dialog;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * UI helper utilities
 *
 * @author zqjasonZhong
 * @since 2020/5/16
 */
public class UIHelper {

    public static String getDevName(String devAddr) {
        if (devAddr == null) return null;
        return getDevName(BluetoothUtil.getRemoteDevice(devAddr));
    }

    public static String getDevName(BluetoothDevice device) {
        if (!PermissionUtil.checkHasConnectPermission(MainApplication.getApplication()) || null == device)
            return "";
        String name = device.getName();
        if (TextUtils.isEmpty(name)) {
            name = device.getAddress();
        }
        return name;
    }

    public static boolean isHeadsetType(int sdkType) {
        boolean isHeadset = false;
        switch (sdkType) {
            case JLChipFlag.JL_CHIP_FLAG_692X_AI_SOUNDBOX:
            case JLChipFlag.JL_CHIP_FLAG_692X_ST_SOUNDBOX:
            case JLChipFlag.JL_CHIP_FLAG_695X_CHARGINGBIN:
            case JLChipFlag.JL_CHIP_FLAG_696X_SOUNDBOX:
            case JLChipFlag.JL_CHIP_FLAG_696X_TWS_SOUNDBOX:
            case JLChipFlag.JL_CHIP_FLAG_695X_SOUND_CARD:
            case JLChipFlag.JL_CHIP_FLAG_MANIFEST_SOUNDBOX:
            case JLChipFlag.JL_CHIP_FLAG_DONGLE_SDK:
                isHeadset = false;
                break;
            case JLChipFlag.JL_CHIP_FLAG_693X_TWS_HEADSET:
            case JLChipFlag.JL_CHIP_FLAG_697X_TWS_HEADSET:
            case JLChipFlag.JL_CHIP_FLAG_MANIFEST_EARPHONE:
                isHeadset = true;
                break;
        }
        return isHeadset;
    }

    public static boolean isHeadsetByDeviceType(int deviceType) {
        boolean isHeadset = false;
        switch (deviceType) {
            case JL_DeviceType.JL_DEVICE_TYPE_TWS_HEADSET_V1:
            case JL_DeviceType.JL_DEVICE_TYPE_TWS_HEADSET_V2:
                isHeadset = true;
                break;
        }
        return isHeadset;
    }

    public static boolean isSoundCardType(int sdkType) {
        return JLChipFlag.JL_CHIP_FLAG_695X_SOUND_CARD == sdkType;
    }

    public static boolean isCanUseTwsCmd(int sdkType) {
        boolean isTwsProduct;
        isTwsProduct = sdkType == JLChipFlag.JL_CHIP_FLAG_693X_TWS_HEADSET
                || sdkType == JLChipFlag.JL_CHIP_FLAG_697X_TWS_HEADSET
                || sdkType == JLChipFlag.JL_CHIP_FLAG_696X_SOUNDBOX
                || sdkType == JLChipFlag.JL_CHIP_FLAG_695X_SOUND_CARD
                || sdkType == JLChipFlag.JL_CHIP_FLAG_696X_TWS_SOUNDBOX
                || sdkType == JLChipFlag.JL_CHIP_FLAG_MANIFEST_EARPHONE
                || sdkType == JLChipFlag.JL_CHIP_FLAG_MANIFEST_SOUNDBOX;

        return isTwsProduct;
    }

    public static boolean isSupportTws(BluetoothDevice device) {
        if (!RCSPController.isInit()) return false;
        return isSupportTws(RCSPController.getInstance(), device);
    }

    public static boolean isSupportTws(RCSPController controller, BluetoothDevice device) {
        if (null == controller) return false;
        final DeviceInfo deviceInfo = controller.getDeviceInfo(device);
        if (null == deviceInfo) return false;
        if (deviceInfo.isSupportDevConfigure()) {
            DeviceConfiguration deviceConfiguration = controller.getDeviceConfiguration(device);
            if (deviceConfiguration instanceof TwsHeadsetConfiguration) {
                TwsHeadsetConfiguration twsHeadsetCfg = (TwsHeadsetConfiguration) deviceConfiguration;
                boolean isSupportFunctionConfiguration = twsHeadsetCfg.isSupportFunctionConfiguration();
                if (isSupportFunctionConfiguration) {
                    return twsHeadsetCfg.isSupportTws();
                }
            } else if (deviceConfiguration instanceof SoundBoxConfiguration) {
                return ((SoundBoxConfiguration) deviceConfiguration).isSupportTws();
            } else if (deviceConfiguration instanceof DongleConfiguration) {
                return ((DongleConfiguration) deviceConfiguration).isSupportTws();
            }
        }
        return isCanUseTwsCmd(deviceInfo.getSdkType());
    }

    public static String getCacheBleAddr(HistoryBluetoothDevice device) {
        String bleAddr = null;
        if (device != null) {
            if (device.getType() == BluetoothConstant.PROTOCOL_TYPE_BLE) {
                bleAddr = device.getAddress();
            } else {
                bleAddr = DeviceAddrManager.getInstance().getDeviceAddr(device.getAddress());
            }
        }
        return bleAddr;
    }

    public static boolean isContainsBoundedEdrList(Context context, String addr) {
        if (!PermissionUtil.checkHasConnectPermission(context)) return false;
        if (BluetoothAdapter.getDefaultAdapter() == null) return false;
        Set<BluetoothDevice> devices = BluetoothAdapter.getDefaultAdapter().getBondedDevices();
        if (devices != null && BluetoothAdapter.checkBluetoothAddress(addr)) {
            for (BluetoothDevice device : devices) {
                if (device.getType() == BluetoothDevice.DEVICE_TYPE_LE) continue;
                if (addr.equals(device.getAddress())) {
                    return true;
                }
            }
        }
        return false;
    }

    public static ADVInfoResponse convertADVInfoFromDevBroadcastMsg(DevBroadcastMsg broadcastMsg) {
        if (broadcastMsg == null) return null;
        ADVInfoResponse advInfo = new ADVInfoResponse();
        advInfo.setVid(broadcastMsg.getVid());
        advInfo.setUid(broadcastMsg.getUid());
        advInfo.setPid(broadcastMsg.getPid());
        advInfo.setLeftDeviceQuantity(broadcastMsg.getLeftDeviceQuantity());
        advInfo.setLeftCharging(broadcastMsg.isLeftCharging());
        advInfo.setRightDeviceQuantity(broadcastMsg.getRightDeviceQuantity());
        advInfo.setRightCharging(broadcastMsg.isRightCharging());
        advInfo.setChargingBinQuantity(broadcastMsg.getChargingBinQuantity());
        advInfo.setDeviceCharging(broadcastMsg.isDeviceCharging());
        return advInfo;
    }

    public static ADVInfoResponse convertADVInfoFromBleScanMessage(BleScanMessage bleScanMessage) {
        if (bleScanMessage == null) return null;
        ADVInfoResponse advInfo = new ADVInfoResponse();
        advInfo.setVid(bleScanMessage.getVid());
        advInfo.setUid(bleScanMessage.getUid());
        advInfo.setPid(bleScanMessage.getPid());
        advInfo.setLeftDeviceQuantity(bleScanMessage.getLeftDeviceQuantity());
        advInfo.setLeftCharging(bleScanMessage.isLeftCharging());
        advInfo.setRightDeviceQuantity(bleScanMessage.getRightDeviceQuantity());
        advInfo.setRightCharging(bleScanMessage.isRightCharging());
        advInfo.setChargingBinQuantity(bleScanMessage.getChargingBinQuantity());
        advInfo.setDeviceCharging(bleScanMessage.isDeviceCharging());
        return advInfo;
    }

    public static BleScanMessage convertBleScanMsgFromNotifyADVInfo(NotifyAdvInfoParam advInfo) {
        if (advInfo == null) return null;
        return new BleScanMessage()
                .setSeq(advInfo.getSeq())
                .setAction(advInfo.getAction())
                .setVid(advInfo.getVid())
                .setUid(advInfo.getUid())
                .setPid(advInfo.getPid())
                .setEdrAddr(advInfo.getEdrAddr())
                .setDeviceType(advInfo.getDeviceType())
                .setVersion(advInfo.getVersion())
                .setLeftCharging(advInfo.isLeftCharging())
                .setLeftDeviceQuantity(advInfo.getLeftDeviceQuantity())
                .setRightCharging(advInfo.isRightCharging())
                .setRightDeviceQuantity(advInfo.getRightDeviceQuantity())
                .setDeviceCharging(advInfo.isDeviceCharging())
                .setChargingBinQuantity(advInfo.getChargingBinQuantity())
                .setConnectWay(advInfo.getConnectWay())
                .setSupportChargingCase(advInfo.isSupportChargingCase());
    }

    public static boolean compareBleScanMessage(BleScanMessage last, BleScanMessage current) {
        if (last == null || current == null) return false;
        boolean ret = false;
        if (last.getVid() == current.getVid() && last.getUid() == current.getUid()
                && last.getPid() == current.getPid()) { //Check whether the advertising packet info is from the same device
            if (last.getAction() == current.getAction() && last.getSeq() == current.getSeq() //Check whether the action and seq are unchanged
                    && last.getLeftDeviceQuantity() == current.getLeftDeviceQuantity()  //Check whether the left device battery level is unchanged
                    && last.isLeftCharging() == current.isLeftCharging()  //Check whether the left device charging state is unchanged
                    && last.getRightDeviceQuantity() == current.getRightDeviceQuantity() //Check whether the right device battery level is unchanged
                    && last.isRightCharging() == current.isRightCharging() //Check whether the right device charging state is unchanged
                    && last.getChargingBinQuantity() == current.getChargingBinQuantity() //Check whether the charging case battery level is unchanged
                    && last.isDeviceCharging() == current.isDeviceCharging()) {//Check whether the charging case charging state is unchanged
                ret = true; //Treat the data as unchanged
            }
        }
        return ret;
    }

    public static String getCacheDeviceName(BluetoothDevice device) {
        if (device != null) {
            String devName;
            HistoryBluetoothDevice historyBluetoothDevice = DeviceAddrManager.getInstance().findHistoryBluetoothDevice(device);
            devName = getCacheDeviceName(historyBluetoothDevice);
            if (TextUtils.isEmpty(devName)) {
                return getDevName(device);
            }
            return devName;
        }
        return null;
    }

    public static String getCacheDeviceName(HistoryBluetoothDevice history) {
        if (history != null) {
            return getCacheDeviceName(history.getName(), history.getType(), history.getAddress());
        }
        return null;
    }

    public static String getCacheDeviceName(String name, int protocol, String address) {
        String deviceName = name;
        if (protocol == BluetoothConstant.PROTOCOL_TYPE_SPP) {
            String mappedAddr = DeviceAddrManager.getInstance().getDeviceAddr(address);
            if (BluetoothAdapter.checkBluetoothAddress(mappedAddr) && !mappedAddr.equals(address)) {
                BluetoothDevice device = BluetoothUtil.getRemoteDevice(mappedAddr);
                String devName = device == null || !PermissionUtil.checkHasConnectPermission(MainApplication.getApplication()) ? "" : device.getName();
                if (!TextUtils.isEmpty(devName)) {
                    deviceName = devName;
                }
            }
        }
        return deviceName;
    }

    /**
     * Convert a timestamp to a descriptive date (yesterday, today, tomorrow)
     *
     * @param timestamp timestamp
     * @return descriptive date
     */
    public static String descriptiveData(Context context, long timestamp) {
        String descriptiveText = null;
        String format = "yyyy-MM-dd HH:mm";
        //Current time
        Calendar currentTime = Calendar.getInstance();
        //Time to convert
        Calendar time = Calendar.getInstance();
        time.setTimeInMillis(timestamp);
        //Same year
        if (currentTime.get(Calendar.YEAR) == time.get(Calendar.YEAR)) {
            //Get the day-of-year for each and subtract to get the difference
            switch (currentTime.get(Calendar.DAY_OF_YEAR) - time.get(Calendar.DAY_OF_YEAR)) {
                case 1://The current date is one day after the target, so the target is yesterday
                    if (context != null) {
                        descriptiveText = context.getString(R.string.yesterday);
                    } else {
                        descriptiveText = "昨天";
                    }
                    format = "HH:mm";
                    break;
                case 0://Current and target are the same day: today
                    if (context != null) {
                        descriptiveText = context.getString(R.string.today);
                    } else {
                        descriptiveText = "今天";
                    }
                    format = "HH:mm";
                    break;
                case -1://The current date is one day before the target, so the target is tomorrow
                    if (context != null) {
                        descriptiveText = context.getString(R.string.tomorrow);
                    } else {
                        descriptiveText = "明天";
                    }
                    format = "HH:mm";
                    break;
                default:
                    descriptiveText = null;
                    format = "yyyy-MM-dd HH:mm";
                    break;
            }
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(format, Locale.getDefault());
        String formatDate = simpleDateFormat.format(time.getTime());
        if (!TextUtils.isEmpty(descriptiveText)) {
            return descriptiveText + " " + formatDate;
        }
        return formatDate;
    }

    public static List<LocationInfo> getLocationInfosByHistoryDevice(HistoryBluetoothDevice history) {
        if (history == null) return new ArrayList<>();
        List<LocationInfo> locationInfos = new ArrayList<>();
        ADVInfoResponse advInfo = DeviceStatusManager.getInstance().getAdvInfo(BluetoothUtil.getRemoteDevice(history.getAddress()));
        JL_Log.d("zzc_search", "getLocationInfosByHistoryDevice >> history = " + history + "\n advInfo = " + advInfo);
        boolean isHandler = false;
        if (advInfo != null) {
            if (advInfo.getLeftDeviceQuantity() > 0 && advInfo.getRightDeviceQuantity() > 0) { //TWS connected
                locationInfos.add(new LocationInfo(history.getLeftDevLatitude(), history.getLeftDevLongitude(), history.getLeftDevUpdateTime()));
                isHandler = true;
            } else if (advInfo.getLeftDeviceQuantity() == 0 && advInfo.getRightDeviceQuantity() > 0) { //Only the right earbud connected
                locationInfos.add(new LocationInfo(history.getRightDevLatitude(), history.getRightDevLongitude(), history.getRightDevUpdateTime(), LocationInfo.DEVICE_FLAG_RIGHT));
                locationInfos.add(new LocationInfo(history.getLeftDevLatitude(), history.getLeftDevLongitude(), history.getLeftDevUpdateTime(), LocationInfo.DEVICE_FLAG_LEFT));
                isHandler = true;
            } else if (advInfo.getRightDeviceQuantity() == 0 && advInfo.getLeftDeviceQuantity() > 0) { //Only the left earbud connected
                locationInfos.add(new LocationInfo(history.getLeftDevLatitude(), history.getLeftDevLongitude(), history.getLeftDevUpdateTime(), LocationInfo.DEVICE_FLAG_LEFT));
                locationInfos.add(new LocationInfo(history.getRightDevLatitude(), history.getRightDevLongitude(), history.getRightDevUpdateTime(), LocationInfo.DEVICE_FLAG_RIGHT));
                isHandler = true;
            }
        }
        //Handle other cases
        if (!isHandler) {
            if (history.getLeftDevLatitude() != 0 || history.getLeftDevLongitude() != 0) {
                if (history.getRightDevLatitude() == 0 && history.getRightDevLatitude() == 0) { //Right device latitude/longitude is 0
                    int deviceFlag = history.getRightDevUpdateTime() > 0 ? LocationInfo.DEVICE_FLAG_LEFT : LocationInfo.DEVICE_FLAG_NONE;
                    locationInfos.add(new LocationInfo(history.getLeftDevLatitude(), history.getLeftDevLongitude(), history.getLeftDevUpdateTime(), deviceFlag));
                } else { //Both left and right devices have latitude/longitude; check whether they match, then check the update time
                    //Left and right earbud latitude/longitude match and the update time is the same
                    if (history.getLeftDevLatitude() == history.getRightDevLatitude() && history.getLeftDevLongitude() == history.getRightDevLongitude()
                            && history.getLeftDevUpdateTime() == history.getRightDevUpdateTime()) {
                        locationInfos.add(new LocationInfo(history.getLeftDevLatitude(), history.getLeftDevLongitude(),
                                history.getLeftDevUpdateTime()));
                    } else {
                        if (history.getLeftDevUpdateTime() >= history.getRightDevUpdateTime()) { //Make sure the first one is the most recently updated
                            locationInfos.add(new LocationInfo(history.getLeftDevLatitude(), history.getLeftDevLongitude(), history.getLeftDevUpdateTime(), LocationInfo.DEVICE_FLAG_LEFT));
                            locationInfos.add(new LocationInfo(history.getRightDevLatitude(), history.getRightDevLongitude(), history.getRightDevUpdateTime(), LocationInfo.DEVICE_FLAG_RIGHT));
                        } else {
                            locationInfos.add(new LocationInfo(history.getRightDevLatitude(), history.getRightDevLongitude(), history.getRightDevUpdateTime(), LocationInfo.DEVICE_FLAG_RIGHT));
                            locationInfos.add(new LocationInfo(history.getLeftDevLatitude(), history.getLeftDevLongitude(), history.getLeftDevUpdateTime(), LocationInfo.DEVICE_FLAG_LEFT));
                        }
                    }
                }
            } else { //Left earbud latitude/longitude is 0
                if (history.getRightDevLatitude() != 0 || history.getRightDevLongitude() != 0) {
                    locationInfos.add(new LocationInfo(history.getRightDevLatitude(), history.getRightDevLongitude(), history.getRightDevUpdateTime(), LocationInfo.DEVICE_FLAG_RIGHT));
                }
            }
        }
        JL_Log.d("zzc_search", "getLocationInfosByHistoryDevice >> size = " + locationInfos.size());
        return locationInfos;
    }

    public static boolean isEdrConnect(String edrAddress) {
        BluetoothDevice device = BluetoothUtil.getRemoteDevice(edrAddress);
        if (device == null) return false;
        List<BluetoothDevice> connectedList = BluetoothUtil.getSystemConnectedBtDeviceList();
        return connectedList.contains(device);
    }

    public static void setVisibility(View view, int visibility) {
        if (null == view) return;
        final int oldValue = view.getVisibility();
        if (oldValue != visibility) {
            view.setVisibility(visibility);
        }
    }

    public static void show(View view) {
        setVisibility(view, View.VISIBLE);
    }

    public static void gone(View view) {
        setVisibility(view, View.GONE);
    }

    public static void hide(View view) {
        setVisibility(view, View.INVISIBLE);
    }

    public static void showAppSettingDialog(@NonNull Fragment context, @NonNull String content) {
        Jl_Dialog jl_dialog = Jl_Dialog.builder()
                .title(context.getString(R.string.permission))
                .content(content)
                .right(context.getString(R.string.setting))
                .rightClickListener((v, dialogFragment) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", context.requireContext().getPackageName(), null);
                    intent.setData(uri);
                    context.startActivity(intent);
                    dialogFragment.dismiss();
                })
                .left(context.getString(R.string.cancel))
                .leftClickListener((v, dialogFragment) -> {
                    dialogFragment.dismiss();
                })
                .build();
        jl_dialog.show(context.getChildFragmentManager(), "showAppSettingDialog");
    }

    public static void showAppSettingDialog(@NonNull FragmentActivity context, @NonNull String content) {
        Jl_Dialog jl_dialog = Jl_Dialog.builder()
                .title(context.getString(R.string.permission))
                .content(content)
                .right(context.getString(R.string.setting))
                .rightClickListener((v, dialogFragment) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    Uri uri = Uri.fromParts("package", context.getPackageName(), null);
                    intent.setData(uri);
                    context.startActivity(intent);
                    dialogFragment.dismiss();
                })
                .left(context.getString(R.string.cancel))
                .leftClickListener((v, dialogFragment) -> {
                    dialogFragment.dismiss();
                })
                .build();
        jl_dialog.show(context.getSupportFragmentManager(), "showAppSettingDialog");
    }

    /**
     * Check whether the item at the given position in a RecyclerView is within the visible area of the screen
     *
     * @param recyclerView      RecyclerView instance
     * @param position          position of the item to check in the adapter
     * @param completelyVisible whether it must be fully visible (true: fully visible, false: partly visible)
     * @return true if it is in the visible area
     */
    public static boolean isItemVisible(@NonNull RecyclerView recyclerView, int position, boolean completelyVisible) {
        RecyclerView.ViewHolder viewHolder = recyclerView.findViewHolderForAdapterPosition(position);
        if (viewHolder == null) {
            // The ViewHolder may not be created yet or may have been recycled (the item is not on screen)
            return false;
        }

        View view = viewHolder.itemView;
        Rect rect = new Rect();
        // Get the visible rectangle of the view relative to the RecyclerView
        boolean isVisible = recyclerView.getChildVisibleRect(view, rect, null);

        if (!isVisible) {
            // The view is completely invisible
            return false;
        }

        if (completelyVisible) {
            // Check for full visibility: the rect's size should equal the view's size
            return rect.width() == view.getWidth() && rect.height() == view.getHeight();
        } else {
            // Partial visibility is enough
            return true;
        }
    }

    /**
     * Update the text settings layout UI
     *
     * @param binding     ItemSettingsBinding layout controller
     * @param title       String title
     * @param value       String content
     * @param isShowArrow boolean whether to show the arrow
     * @param isShowLine  boolean whether to show the underline
     * @param callback    View.OnClickListener click callback
     */
    public static void updateItemSettingsTextUI(@NonNull ItemSettingsBinding binding, String title, String value,
                                                boolean isShowArrow, boolean isShowLine, View.OnClickListener callback) {
        if (null != title) {
            binding.tvItemSettingsName.setText(title);
        }
        if (null != value) {
            binding.tvItemSettingsValue.setText(value);
        }
        binding.tvItemSettingsValue.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, isShowArrow ? R.drawable.ic_little_right_arrow : 0, 0);
        if (isShowLine) {
            show(binding.viewItemSettingsLine);
        } else {
            gone(binding.viewItemSettingsLine);
        }
        if (null != callback) {
            binding.getRoot().setOnClickListener(callback);
        }
    }

    /**
     * Update the settings layout UI with a switch
     *
     * @param binding  ItemSettingsSwitchBinding layout controller
     * @param title    String title
     * @param iconId   int icon resource ID
     * @param isOn     boolean whether enabled
     * @param listener CompoundButton.OnCheckedChangeListener switch listener
     */
    public static void updateItemSettingsSwitchUI(@NonNull ItemSettingsSwitchBinding binding, String title, int iconId, boolean isOn,
                                                  CompoundButton.OnCheckedChangeListener listener) {
        if (null != title) {
            binding.tvTitle.setText(title);
        }
        if (iconId != Integer.MIN_VALUE) {
            if (iconId == 0) {
                gone(binding.ivImage);
            } else {
                show(binding.ivImage);
                binding.ivImage.setImageResource(iconId);
            }
        }
        binding.switchBtn.setCheckedNoEvent(isOn);
        if (null != listener) {
            binding.switchBtn.setOnCheckedChangeListener(listener);
        }
    }

    public static void updateItemSettingsProgressUI(@NonNull ItemSettingProgressBinding binding, String title, int progress,
                                                    SeekBar.OnSeekBarChangeListener listener) {
        updateItemSettingsProgressUI(binding, title, progress, CommonUtil.formatString("%d%%", progress), listener);
    }

    /**
     * Update the settings layout UI with a progress bar
     *
     * @param binding      ItemSettingProgressBinding layout controller
     * @param title        String title
     * @param progress     int progress
     * @param progressText String progress text
     * @param listener     SeekBar.OnSeekBarChangeListener progress change listener
     */
    public static void updateItemSettingsProgressUI(@NonNull ItemSettingProgressBinding binding, String title, int progress, String progressText,
                                                    SeekBar.OnSeekBarChangeListener listener) {
        if (null != title) {
            binding.tvName.setText(title);
        }
        if (progress >= 0 && progress <= binding.sbProgress.getMax()) {
            binding.sbProgress.setProgress(progress);
        }
        if (null != listener) {
            binding.sbProgress.setOnSeekBarChangeListener(listener);
        }
        if (null != progressText) {
            binding.tvProgress.setText(progressText);
        }
    }

}
