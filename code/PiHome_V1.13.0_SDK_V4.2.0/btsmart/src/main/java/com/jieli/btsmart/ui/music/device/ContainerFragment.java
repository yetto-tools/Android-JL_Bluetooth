package com.jieli.btsmart.ui.music.device;

import android.annotation.SuppressLint;
import android.bluetooth.BluetoothDevice;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.jieli.bluetooth.bean.device.DeviceInfo;
import com.jieli.bluetooth.bean.device.music.MusicStatusInfo;
import com.jieli.bluetooth.bean.device.status.DevStorageInfo;
import com.jieli.bluetooth.constant.StateCode;
import com.jieli.bluetooth.impl.rcsp.RCSPController;
import com.jieli.bluetooth.interfaces.rcsp.callback.BTRcspEventCallback;
import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.BuildConfig;
import com.jieli.btsmart.R;
import com.jieli.btsmart.ui.ContentActivity;
import com.jieli.btsmart.ui.base.BaseFragment;
import com.jieli.filebrowse.FileBrowseManager;
import com.jieli.filebrowse.bean.FileStruct;
import com.jieli.filebrowse.bean.SDCardBean;
import com.jieli.filebrowse.interfaces.FileObserver;

import java.util.List;

import static com.jieli.bluetooth.constant.AttrAndFunCode.SYS_INFO_FUNCTION_MUSIC;

/**
 * Device file list screen
 */
public class ContainerFragment extends BaseFragment implements FileObserver, TabLayout.OnTabSelectedListener {
    public static final String KEY_TYPE = "type";
    public static final String KEY_DEVICE_INDEX = "index";
    private final RCSPController mRCSPController = RCSPController.getInstance();

    private TabLayout tlDevice;
    private ViewPager2 vp2Device;
    private int mType;//0: SD card, 1: USB; see SDCardBean type
    private List<SDCardBean> cacheOnLineCards;
    private boolean sdCardBeanOnLineStatusChange = false;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        final DeviceInfo deviceInfo = mRCSPController.getDeviceInfo();
        if (deviceInfo != null) {
            final DevStorageInfo devStorageInfo = deviceInfo.getDevStorageInfo();
            if (devStorageInfo != null) {
                cacheOnLineCards = devStorageInfo.getStorageStates();
            }
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_container, container, false);
        tlDevice = view.findViewById(R.id.tl_device);
        vp2Device = view.findViewById(R.id.vp2_device);

        hideTopBar();

        if (getArguments() != null) {
            mType = getArguments().getInt(KEY_TYPE, -1);
            if (mType == -1) {
                throw new RuntimeException("Device type was not provided");
            }
        }
        JL_Log.d(TAG, "onCreateView >> " + mType);
        vp2Device.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return (Fragment) tlDevice.getTabAt(position).getTag();
            }

            @Override
            public int getItemCount() {
                return tlDevice.getTabCount();
            }
        });

        vp2Device.registerOnPageChangeCallback(pageChangeCallback);
        tlDevice.addOnTabSelectedListener(this);
        refreshView(mType);
        FileBrowseManager.getInstance().addFileObserver(this);
        mRCSPController.addBTRcspEventCallback(mBtEventCallback);

        view.findViewById(R.id.ib_device_back).setOnClickListener(v -> {
            requireActivity().finish();
        });
        return view;
    }

    @Override
    public void onDestroyView() {
        vp2Device.unregisterOnPageChangeCallback(pageChangeCallback);
        FileBrowseManager.getInstance().removeFileObserver(this);
        tlDevice.removeOnTabSelectedListener(this);
        mRCSPController.removeBTRcspEventCallback(mBtEventCallback);
        super.onDestroyView();
    }


    @Override
    public void onSdCardStatusChange(List<SDCardBean> onLineCards) {
        DeviceInfo deviceInfo = mRCSPController.getDeviceInfo();
        if (null == deviceInfo || null == deviceInfo.getDevStorageInfo()
                || deviceInfo.getDevStorageInfo().isDeviceReuse()) {
            JL_Log.d(TAG, "onSdCardStatusChange >> " + mType);
            requireActivity().finish();
        }
    }


    @Override
    public void onTabSelected(TabLayout.Tab tab) {
        vp2Device.setCurrentItem(tab.getPosition(), false);
    }

    @SuppressLint("NotifyDataSetChanged")
    private void refreshView(int type) {
        tlDevice.removeAllTabs();
        //Filter out devices of a different type
        int i = 0;
        List<SDCardBean> list = FileBrowseManager.getInstance().getOnlineDev();

        if (BuildConfig.DEBUG && list.isEmpty() && !mRCSPController.isDeviceConnected()) {
            SDCardBean sdCardBean = new SDCardBean();
            sdCardBean.setIndex(type);
            sdCardBean.setType(type);
            sdCardBean.setOnline(true);
            if (type == 0) {
                sdCardBean.setName(getString(R.string.sd_card));
            } else {
                sdCardBean.setName(getString(R.string.udisk));
            }
            list.add(sdCardBean);
        }

        for (SDCardBean sdCardBean : list) {
            if (type == sdCardBean.getType()) {
                tlDevice.addTab(createTab(sdCardBean), i++ == 0);
            }
        }

        //Exit the activity when there are no online devices
        if (tlDevice.getTabCount() < 1) {
            JL_Log.d(TAG, "refreshView >> " + mType);
            requireActivity().finish();
            return;
        }
        vp2Device.setUserInputEnabled(tlDevice.getTabCount() > 1);
        tlDevice.setSelectedTabIndicator((tlDevice.getTabCount() > 1) ? R.drawable.tab_indicator_device_music : R.drawable.tab_indicator_device_music_none);
        if (vp2Device.getAdapter() != null) {
            vp2Device.getAdapter().notifyDataSetChanged();
        }
    }


    private TabLayout.Tab createTab(SDCardBean bean) {
        TabLayout.Tab tab = tlDevice.newTab();
        FilesFragment filesFragment = FilesFragment.newInstance(bean);
        tab.setTag(filesFragment);
        TextView view = (TextView) LayoutInflater.from(getContext()).inflate(R.layout.tab_device, null, false);
        view.setText(bean.getName());
        tab.setCustomView(view);
        return tab;
    }


    private final ViewPager2.OnPageChangeCallback pageChangeCallback = new ViewPager2.OnPageChangeCallback() {
        @Override
        public void onPageSelected(int position) {
            super.onPageSelected(position);
            tlDevice.selectTab(tlDevice.getTabAt(position));
        }

        @Override
        public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {
            super.onPageScrolled(position, positionOffset, positionOffsetPixels);
            tlDevice.setScrollPosition(position, positionOffset, positionOffset > 0.7);
        }
    };

    private final BTRcspEventCallback mBtEventCallback = new BTRcspEventCallback() {
        @Override
        public void onConnection(BluetoothDevice device, int status) {
            if (status != StateCode.CONNECTION_OK && status != StateCode.CONNECTION_CONNECTED) {
                JL_Log.d(TAG, "onConnection >> " + mType);
                requireActivity().finish();
            }
        }

        @Override
        public void onDevStorageInfoChange(BluetoothDevice device, DevStorageInfo storageInfo) {
            super.onDevStorageInfoChange(device, storageInfo);
            //Case 1: this change did not change the SD card state
            //Case 2: the SD card state changed this time, but no song is playing
            DeviceInfo deviceInfo = mRCSPController.getDeviceInfo();
            List<SDCardBean> currentOnLineCards = deviceInfo.getDevStorageInfo().getStorageStates();
            //Check whether the current mode is still music mode
            if (deviceInfo.getCurFunction() == SYS_INFO_FUNCTION_MUSIC) {//The current mode is music mode
                //Check whether a device of the current type is still online
                boolean isHasCurrentTypeOnlineDevice = false;
                //Whether an online storage device exists
                boolean isHasOnlineDevice = false;
                for (SDCardBean sdCardBean : currentOnLineCards) {
                    if (sdCardBean.isOnline()) {
                        if (sdCardBean.getType() == mType) {
                            isHasCurrentTypeOnlineDevice = true;
                        }
                        if (sdCardBean.getType() == SDCardBean.SD || sdCardBean.getType() == SDCardBean.USB) {
                            isHasOnlineDevice = true;
                        }
                    }
                }
                if (isHasCurrentTypeOnlineDevice) {  //Check whether a device of the current type is still online
                    refreshView(mType);
                } else if (isHasOnlineDevice) {//Whether an online storage device exists; if it is a different storage device type, switch to a different page
                    Bundle bundle = null;
                    if (mType == SDCardBean.USB) {
                        bundle = new Bundle();
                        bundle.putInt(ContainerFragment.KEY_TYPE, SDCardBean.SD);
                    } else if (mType == SDCardBean.SD) {
                        bundle = new Bundle();
                        bundle.putInt(ContainerFragment.KEY_TYPE, SDCardBean.USB);
                    }
                    if (bundle != null) {
                        requireActivity().finish();
                        ContentActivity.startActivity(getContext(), ContainerFragment.class.getCanonicalName(), bundle);
                    }
                    return;
                } else {//No storage device online
                    requireActivity().finish();
                    return;
                }
            }
            if (cacheOnLineCards == null) {
                sdCardBeanOnLineStatusChange = true;
            } else {
                sdCardBeanOnLineStatusChange = isOnLineStatusChange(currentOnLineCards);
            }
            cacheOnLineCards = currentOnLineCards;
        }

        /**
         * Device mode changed callback
         *
         * @param device Bluetooth device
         * @param mode   current device mode
         */
        @Override
        public void onDeviceModeChange(BluetoothDevice device, int mode) {
            if (mode != SYS_INFO_FUNCTION_MUSIC) {
                requireActivity().finish();
            } else {
                checkMusicPlayDevice();
            }
        }

        /**
         * Music playback state callback
         *
         * @param device     Bluetooth device
         * @param statusInfo music state
         */
        @Override
        public void onMusicStatusChange(BluetoothDevice device, MusicStatusInfo statusInfo) {
            checkMusicPlayDevice();
        }
    };

    private void checkMusicPlayDevice() {
        DeviceInfo deviceInfo = mRCSPController.getDeviceInfo();
        if (deviceInfo.getCurFunction() == SYS_INFO_FUNCTION_MUSIC) {//The current mode is music mode
            if (!sdCardBeanOnLineStatusChange) return;//The state of a different storage type from the one being browsed (e.g., USB) changed (SD card)
            MusicStatusInfo musicStatusInfo = deviceInfo.getMusicStatusInfo();
            int currentPlaySDCardBean = SDCardBean.SD;
            switch (musicStatusInfo.getCurrentDev()) {
                case SDCardBean.INDEX_USB:
                    currentPlaySDCardBean = SDCardBean.USB;
                    break;
                case SDCardBean.INDEX_SD0:
                case SDCardBean.INDEX_SD1:
                    currentPlaySDCardBean = SDCardBean.SD;
                    break;
                case SDCardBean.INDEX_FLASH:
                case SDCardBean.INDEX_FLASH2:
                    currentPlaySDCardBean = SDCardBean.FLASH;
                    break;
                case SDCardBean.INDEX_LINE_IN:
                    currentPlaySDCardBean = SDCardBean.LINEIN;
                    break;
            }
            boolean isSameDev = currentPlaySDCardBean == this.mType;
            boolean isPlay = musicStatusInfo.isPlay();
            if (!isSameDev && isPlay) {
                Bundle bundle = null;
                if (currentPlaySDCardBean == SDCardBean.USB) {
                    bundle = new Bundle();
                    bundle.putInt(ContainerFragment.KEY_TYPE, 1);
                } else if (currentPlaySDCardBean == SDCardBean.SD) {
                    bundle = new Bundle();
                    bundle.putInt(ContainerFragment.KEY_TYPE, 0);
                }
                if (bundle != null) {
                    requireActivity().finish();
                    ContentActivity.startActivity(getContext(), ContainerFragment.class.getCanonicalName(), bundle);
                }
            }
        }
    }

    private boolean isOnLineStatusChange(List<SDCardBean> currentOnLineCards) {
        boolean onLineStatusChange = false;
        if (this.mType == SDCardBean.SD) {//Currently browsing the SD card
            boolean cacheOnLine = false;
            boolean currentOnLine = false;
            if (cacheOnLineCards != null) {
                for (SDCardBean sdCardBean : cacheOnLineCards) {
                    if (sdCardBean.getIndex() == SDCardBean.INDEX_USB) {
                        cacheOnLine = sdCardBean.isOnline();
                    }
                }
            }
            for (SDCardBean sdCardBean : currentOnLineCards) {
                if (sdCardBean.getIndex() == SDCardBean.INDEX_USB) {
                    currentOnLine = sdCardBean.isOnline();
                }
            }
            onLineStatusChange = cacheOnLine != currentOnLine;
        } else if (this.mType == SDCardBean.USB) {//Currently browsing USB
            boolean cacheOnLine1 = false;
            boolean cacheOnLine2 = false;
            boolean currentOnLine1 = false;
            boolean currentOnLine2 = false;
            if (cacheOnLineCards != null) {
                for (SDCardBean sdCardBean : cacheOnLineCards) {
                    if (sdCardBean.getIndex() == SDCardBean.INDEX_SD0) {
                        cacheOnLine1 = sdCardBean.isOnline();
                    } else if (sdCardBean.getIndex() == SDCardBean.INDEX_SD1) {
                        cacheOnLine2 = sdCardBean.isOnline();
                    }
                }
            }
            for (SDCardBean sdCardBean : currentOnLineCards) {
                if (sdCardBean.getIndex() == SDCardBean.INDEX_SD0) {
                    currentOnLine1 = sdCardBean.isOnline();
                } else if (sdCardBean.getIndex() == SDCardBean.INDEX_SD1) {
                    currentOnLine2 = sdCardBean.isOnline();
                }
            }
            onLineStatusChange = (cacheOnLine1 != currentOnLine1) || (cacheOnLine2 != currentOnLine2);
        }
        return onLineStatusChange;
    }

    //Callback to ignore processing; placed at the end of the file
    @Override
    public void onFileReceiver(List<FileStruct> fileStructs) {

    }

    @Override
    public void onFileReadStop(boolean isEnd) {

    }

    @Override
    public void onFileReadStart() {

    }

    @Override
    public void onFileReadFailed(int reason) {

    }

    @Override
    public void OnFlayCallback(boolean success) {

    }


    @Override
    public void onTabUnselected(TabLayout.Tab tab) {

    }

    @Override
    public void onTabReselected(TabLayout.Tab tab) {

    }


}
