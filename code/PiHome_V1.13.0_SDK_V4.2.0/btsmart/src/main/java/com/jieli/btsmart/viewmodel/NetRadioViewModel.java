package com.jieli.btsmart.viewmodel;

import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.OnLifecycleEvent;

import com.jieli.audio.media_player.AudioFocusManager;
import com.jieli.audio.media_player.Music;
import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.tool.network.NetworkHelper;
import com.jieli.btsmart.tool.playcontroller.NetRadioPlayControlImpl;
import com.jieli.btsmart.tool.playcontroller.PlayControlCallback;
import com.jieli.btsmart.tool.playcontroller.PlayControlImpl;
import com.jieli.btsmart.tool.room.DataRepository;
import com.jieli.btsmart.tool.room.entity.UserEntity;
import com.jieli.btsmart.util.AppUtil;
import com.jieli.btsmart.viewmodel.base.BtBasicVM;
import com.jieli.jl_http.bean.NetRadioListInfo;

import java.util.ArrayList;
import java.util.List;

import static com.jieli.btsmart.constant.SConstant.ALLOW_SWITCH_FUN_DISCONNECT;
import static com.jieli.btsmart.tool.playcontroller.PlayControlImpl.MODE_NET_RADIO;
import static com.jieli.btsmart.viewmodel.NetRadioDetailsViewModel.NET_RADIO_PLAY_LIST_TYPE_LOCAL;

/**
 * @ClassName: NetRadio2ViewModel
 * @Description: description of the Java class's purpose
 * @Author: ZhangHuanMing
 * @CreateDate: 2020/11/12 15:52
 */
public class NetRadioViewModel extends BtBasicVM implements LifecycleObserver {
    private final String TAG = NetRadioViewModel.class.getSimpleName();
    public MutableLiveData<NetRadioListInfo> currentPlayRadioInfoLiveData = new MutableLiveData<>();
    public MutableLiveData<Boolean> loadingFailedLiveData = new MutableLiveData<>();
    public MutableLiveData<Boolean> playStateLiveData = new MutableLiveData<>(false);
    public MutableLiveData<Boolean> refreshIconLiveData = new MutableLiveData<>();
    public MutableLiveData<Boolean> dropDownState = new MutableLiveData<>(false);
    public MediatorLiveData<List<NetRadioListInfo>> collectNetRadioLiveData;
    private List<NetRadioListInfo> mLocalNetRadioList = null;
    private MutableLiveData<List<NetRadioListInfo>> mCurrentPlayRadioListLiveData = new MutableLiveData<>();
    private boolean isHandlePauseDeviceMusic = false;
    private boolean mIsItemViewClick = false;
    private UserEntity mUserEntity;

    @OnLifecycleEvent(Lifecycle.Event.ON_CREATE)
    public void onCreate() {
        getNetRadioPlayList();
        PlayControlImpl.getInstance().registerPlayControlListener(mControlCallback);
        PlayControlImpl.getInstance().refresh();
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_PAUSE)
    public void onPause() {
        saveNetRadioPlayList();
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    public void onDestroy() {
        PlayControlImpl.getInstance().unregisterPlayControlListener(mControlCallback);
    }

    /**
     * Set user info
     */
    public void setUserEntity(UserEntity userEntity) {
        mUserEntity = userEntity;
        getCollectedNetRadios();
    }

    public void setLocalNetRadioInfo(List<NetRadioListInfo> localNetRadioList) {
        mLocalNetRadioList = localNetRadioList;
        checkPlayListIsEmpty();
    }

    public void handleAddCollectedNetRadio(NetRadioListInfo radioListInfo) {
        if (currentPlayRadioInfoLiveData.getValue().getId().equals(radioListInfo.getId())) {
            currentPlayRadioInfoLiveData.getValue().getCollectStateLiveData().postValue(true);
        }
        updateNetRadioPlayList(radioListInfo, true);
    }

    public void handleDeleteCollectedNetRadio(NetRadioListInfo deleteNetRadio) {
        if (currentPlayRadioInfoLiveData.getValue().getId().equals(deleteNetRadio.getId())) {
            currentPlayRadioInfoLiveData.getValue().getCollectStateLiveData().postValue(false);
        }
        updateNetRadioPlayList(deleteNetRadio, false);
    }

    public void handlePlayRadioCallback(List<NetRadioListInfo> radioInfos, int position, int listType) {
        mIsItemViewClick = true;
        handleNetRadioListInfo(radioInfos, listType);
        playRadio(radioInfos, position);
    }

    public void playOrPause() {
        if (PlayControlImpl.getInstance().getMode() == MODE_NET_RADIO) {//Current mode is internet radio
            if (!AudioFocusManager.getInstance().isHasAudioFocus() && !PlayControlImpl.getInstance().isPlay()) {//No focus and not playing
                AudioFocusManager.getInstance().requestAudioFocus();//Take focus
            }
            if (!NetworkHelper.getInstance().checkNetworkAvailableAndToast()) return;//Do not play when the network is unavailable
            NetRadioPlayControlImpl.getInstance(AppUtil.getContext()).playOrPause();//Play or pause
        } else {
            NetRadioListInfo currentPlayRadioInfo = currentPlayRadioInfoLiveData.getValue();
            final int noCurrentPlayPosition = -1;
            int currentPlayPosition = currentPlayRadioInfo == null ? noCurrentPlayPosition : currentPlayRadioInfo.getPosition();
            playRadio(mCurrentPlayRadioListLiveData.getValue(), currentPlayPosition);//Other modes need data to be transmitted in
        }
    }

    private void getCollectedNetRadios() {
        if (collectNetRadioLiveData == null)
            collectNetRadioLiveData = DataRepository.getInstance().getCollectedNetRadiosByUserId(mUserEntity.userId);//There may be no data here when used on its own; MediatorLiveData only triggers onChange when there is an observer
    }

    /**
     * Get playlist
     */
    private void getNetRadioPlayList() {
        mCurrentPlayRadioListLiveData = DataRepository.getInstance().getNetRadioPlayList();
        //This local playback info may be usable directly
        currentPlayRadioInfoLiveData = DataRepository.getInstance().getCurrentNetRadioPlayInfo();
    }

    private void checkPlayListIsEmpty() {
        List<NetRadioListInfo> playRadioList = mCurrentPlayRadioListLiveData.getValue();
        if (playRadioList == null || playRadioList.isEmpty()) {//No playback history
            syncLocalNetRadioListInfoToPlayList();
        }
    }

    private void syncLocalNetRadioListInfoToPlayList() {
        if (mLocalNetRadioList != null && !mLocalNetRadioList.isEmpty()) {
            handleNetRadioListInfo(mLocalNetRadioList, NET_RADIO_PLAY_LIST_TYPE_LOCAL);
            syncNetRadioListInfoListToPlayControlList(mLocalNetRadioList);
        }
    }

    /**
     * Sync the internet radio list to the playlist
     *
     * @param
     * @return
     * @description Describe the method's purpose
     */
    private void syncNetRadioListInfoListToPlayControlList(List<NetRadioListInfo> list) {
        List<NetRadioListInfo> listInfo;
        listInfo = list;
        NetRadioListInfo radioInfo = listInfo.get(0);
        setCurrentNetRadioPlayInfo(radioInfo);
        mCurrentPlayRadioListLiveData.setValue(listInfo);//If problems occur, switch back to the main thread
        syncPlayControlPlayList(listInfo, 0);
    }

    private int getCurrentPlayPosition(List<NetRadioListInfo> radioListInfo, String currentPlayNetRadioName) {
        int position = -1;
        if (radioListInfo == null || radioListInfo.isEmpty()) return position;
        for (int i = 0; i < radioListInfo.size(); i++) {
            NetRadioListInfo radioInfo = radioListInfo.get(i);
            if (radioInfo.getName().equals(currentPlayNetRadioName)) {
                position = i;
            }
        }
        return position;
    }

    private void handleNetRadioListInfo(List<NetRadioListInfo> radioInfos, int listType) {
        List<NetRadioListInfo> collectedRadioInfos = collectNetRadioLiveData.getValue();
        for (int i = 0; i < radioInfos.size(); i++) {
            NetRadioListInfo netRadioListInfo = radioInfos.get(i);
            netRadioListInfo.setListType(listType);
            netRadioListInfo.setPosition(i);
            LiveData<Boolean> collectStateLiveData = netRadioListInfo.getCollectStateLiveData();
            if (collectStateLiveData == null) {
                netRadioListInfo.setCollectStateLiveData(new MutableLiveData<>(false));
            }
            boolean isEmptyCollectedList = collectedRadioInfos == null || collectedRadioInfos.isEmpty();
            if (!isEmptyCollectedList && collectedRadioInfos.contains(netRadioListInfo)) {
                changNetRadioListInfoCollectState(netRadioListInfo, true);
            }
        }
    }

    private void changNetRadioListInfoCollectState(NetRadioListInfo netRadioListInfo, boolean isCollect) {
        LiveData<Boolean> collectStateLiveData = netRadioListInfo.getCollectStateLiveData();
        if (collectStateLiveData == null) {
            netRadioListInfo.setCollectStateLiveData(new MutableLiveData<>(isCollect));
        } else if (collectStateLiveData.getValue() == null || collectStateLiveData.getValue() != isCollect) {
            netRadioListInfo.getCollectStateLiveData().setValue(isCollect);
        }
    }

    private void updateNetRadioPlayList(NetRadioListInfo updateInfo, boolean isCollect) {
        List<NetRadioListInfo> playList = mCurrentPlayRadioListLiveData.getValue();
        if (playList == null || playList.isEmpty()) return;
        for (NetRadioListInfo radioListInfo : playList) {
            boolean isSameInfo = radioListInfo.getName().equals(updateInfo.getName());
            if (!isSameInfo) continue;
            changNetRadioListInfoCollectState(radioListInfo, isCollect);
        }
    }

    /**
     * Play internet radio
     *
     * @param radioList list of radios to play
     * @param position  index
     */
    private void playRadio(List<NetRadioListInfo> radioList, int position) {
        if (radioList == null || position < 0) return;
        if (!NetworkHelper.getInstance().checkNetworkAvailableAndToast()) return;//Do not play when the network is unavailable
        mCurrentPlayRadioListLiveData.setValue(radioList);
        setCurrentNetRadioPlayInfo(radioList.get(position));
        boolean isPlayingDeviceMusic = PlayControlImpl.getInstance().getMode() == PlayControlImpl.MODE_MUSIC && PlayControlImpl.getInstance().isPlay();
        if (isPlayingDeviceMusic) {
            isHandlePauseDeviceMusic = true;
            PlayControlImpl.getInstance().pause();
        } else {
            handlePlayRadio();
        }
//        setCurrentNetRadioPlayInfo(radioList.get(position));
    }

    private void handlePlayRadio() {
        List<NetRadioListInfo> playRadioList = mCurrentPlayRadioListLiveData.getValue();
        int position = currentPlayRadioInfoLiveData.getValue().getPosition();
        handlePlayRadioOperation(playRadioList, position);
    }

    private void handlePlayRadioOperation(List<NetRadioListInfo> radioList, int position) {
        if (radioList == null || position < 0) return;
        JL_Log.d(TAG, "handlePlayRadioOperation", "");
        if (ALLOW_SWITCH_FUN_DISCONNECT && !mRCSPController.isDeviceConnected()) {
//            PlayControlImpl.getInstance().updateMode(PlayControlImpl.MODE_BT);
            PlayControlImpl.getInstance().updateMode(MODE_NET_RADIO);
        }
        if (PlayControlImpl.getInstance().getMode() != MODE_NET_RADIO) {
            PlayControlImpl.getInstance().updateMode(MODE_NET_RADIO);
        }
        syncPlayControlPlayList(radioList, position);
        PlayControlImpl.getInstance().play();
//            NetRadioPlayControlImpl.getInstance(AppUtil.getContext()).play();
    }

    /**
     * Sync NetRadioPlayControl's playlist and selected position
     *
     * @param
     * @return
     * @description Describe the method's purpose
     */
    private void syncPlayControlPlayList(List<NetRadioListInfo> radioList, int position) {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < radioList.size(); i++) {
            NetRadioListInfo radioInfo = radioList.get(i);
            Music music1 = new Music();
            music1.setId(i + 1);
            music1.setTitle(radioInfo.getName());
            music1.setUrl(radioInfo.getStream());
            music1.setCoverUrl(radioInfo.getIcon());
            music1.setLocal(4);
            arrayList.add(music1);
        }
        NetRadioPlayControlImpl.getInstance(AppUtil.getContext()).setPlayList(arrayList);
        if (position >= 0) {
            NetRadioPlayControlImpl.getInstance(AppUtil.getContext()).setPlayPosition(position);
        }
    }

    /**
     * Set the current playback info
     */
    private void setCurrentNetRadioPlayInfo(NetRadioListInfo netRadioListInfo) {
        if (netRadioListInfo == null) return;
        JL_Log.d(TAG, "setCurrentNetRadioPlayInfo", "name: " + netRadioListInfo.getName() + "  mIsItemViewClick:  " + mIsItemViewClick + "refreshIconLiveData :  " + refreshIconLiveData);
        currentPlayRadioInfoLiveData.setValue(netRadioListInfo);
        if (!mIsItemViewClick && refreshIconLiveData != null) {
            refreshIconLiveData.postValue(true);
        } else {
            mIsItemViewClick = false;
        }
    }

    /**
     * Favorite the history playlist and the currently playing song info
     */
    private void saveNetRadioPlayList() {
        DataRepository.getInstance().saveNetRadioPlayList(mCurrentPlayRadioListLiveData.getValue(), null);
        DataRepository.getInstance().saveNetRadioCurrentPlayInfo(currentPlayRadioInfoLiveData.getValue(), null);
    }

    private final PlayControlCallback mControlCallback = new PlayControlCallback() {
        @Override
        public void onTitleChange(String title) {
            super.onTitleChange(title);
            JL_Log.d(TAG, "onTitleChange", "title  : " + title);
            if (PlayControlImpl.getInstance().getMode() != MODE_NET_RADIO) return;
            if (null == title) {
                NetRadioListInfo netRadioListInfo = new NetRadioListInfo();
                setCurrentNetRadioPlayInfo(netRadioListInfo);
                return;
            }
            NetRadioListInfo currentPlayRadioInfo = currentPlayRadioInfoLiveData.getValue();
            if (currentPlayRadioInfo != null && title.equals(currentPlayRadioInfo.getName())) {
                JL_Log.d(TAG, "onTitleChange", "title  : " + title);
                return;
            }
            //This handles the case where a Bluetooth device can make the player change the playback position
            List<NetRadioListInfo> playRadioList = mCurrentPlayRadioListLiveData.getValue();
            int playPosition = getCurrentPlayPosition(playRadioList, title);
            if (playPosition < 0 || null == playRadioList) return;
            setCurrentNetRadioPlayInfo(playRadioList.get(playPosition));
        }

        @Override
        public void onModeChange(int mode) {
            super.onModeChange(mode);
            //When the mode changes to music mode and the screen is visible, call onStart
            if (mode != MODE_NET_RADIO) {
                NetRadioPlayControlImpl.getInstance(AppUtil.getContext()).pause();
                playStateLiveData.postValue(false);
            }
        }

        @Override
        public void onPlayStateChange(boolean isPlay) {
            super.onPlayStateChange(isPlay);
            if (PlayControlImpl.getInstance().getMode() == PlayControlImpl.MODE_MUSIC && isHandlePauseDeviceMusic) {
                JL_Log.d(TAG, "onPlayStateChange", "MODE_MUSIC : " + isPlay);
                isHandlePauseDeviceMusic = false;
                handlePlayRadio();
            }
            if (PlayControlImpl.getInstance().getMode() == MODE_NET_RADIO) {
                JL_Log.d(TAG, "onPlayStateChange", "MODE_NET_RADIO  : " + isPlay);
                playStateLiveData.postValue(isPlay);
            }
        }
    };
}
