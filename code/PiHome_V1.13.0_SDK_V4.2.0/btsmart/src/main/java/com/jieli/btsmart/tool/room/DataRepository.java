package com.jieli.btsmart.tool.room;

import android.os.Handler;
import android.os.Looper;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.tool.room.entity.FMCollectInfoEntity;
import com.jieli.btsmart.tool.room.entity.NetRadioCollectAndUserEntity;
import com.jieli.btsmart.tool.room.entity.NetRadioInfoEntity;
import com.jieli.btsmart.tool.room.entity.NetRadioPlayInfoEntity;
import com.jieli.btsmart.tool.room.entity.UserEntity;
import com.jieli.jl_http.bean.NetRadioListInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;

/**
 * @author : HuanMing
 * @e-mail :
 * @date : 2020/6/29 9:49
 * @desc : Repository - RoomTest
 */
public class DataRepository {
    private final String tag = DataRepository.class.getSimpleName();
    private static volatile DataRepository sInstance;
    private final AppDatabase mDatabase;
    private final MediatorLiveData<List<NetRadioListInfo>> mObservableNetRadioCollectInfo;

    private DataRepository(final AppDatabase appDatabase) {
        mDatabase = appDatabase;
        mObservableNetRadioCollectInfo = new MediatorLiveData<>();
    }

    public static DataRepository getInstance(final AppDatabase database) {
        if (sInstance == null) {
            synchronized (DataRepository.class) {
                if (sInstance == null) {
                    sInstance = new DataRepository(database);
                }
            }
        }
        return sInstance;
    }

    public static DataRepository getInstance() {
        return sInstance;
    }

    public LiveData<List<FMCollectInfoEntity>> getFMCollectInfo(String address) {
        return mDatabase.fmCollectInfoDao().getAll(address);
    }

    /**
     * Add user info
     *
     * @param entity   UserEntity user info
     * @param callback DataRepositoryCallback operation result
     */
    public void insertUser(UserEntity entity, DataRepositoryCallback callback) {
        executeTask(() -> {
            List<UserEntity> list = mDatabase.userDao().findUserByUserName(entity.userName);
            JL_Log.d(tag, "insertUser", "size : " + list.size());
            if (list.isEmpty()) {
                if (callback != null)
                    callback.success();
                mDatabase.userDao().insert(entity);
            } else {
                if (callback != null)
                    callback.failed();
            }
        });
    }

    /**
     * Delete user info
     *
     * @param entity user info
     */
    public void deleteUser(UserEntity entity) {
        executeTask(() -> mDatabase.userDao().delete(entity));
    }

    /**
     * Add FM favorite info
     *
     * @param entity   FMCollectInfoEntity FM favorite info
     * @param callback DataRepositoryCallback operation result
     */
    public void insertFMCollectInfo(FMCollectInfoEntity entity, DataRepositoryCallback callback) {
        executeTask(() -> {
            List<FMCollectInfoEntity> list = mDatabase.fmCollectInfoDao().getByAddressAndModeAnd(entity.btDeviceAddress, entity.mode, entity.freq);
            JL_Log.d(tag, "insertFMCollectInfo", "size : " + list.size());
            if (list.isEmpty()) {
                callback.success();
                mDatabase.fmCollectInfoDao().insert(entity);
            } else {
                callback.failed();
            }
        });
    }

    /**
     * Delete FM favorite info
     */
    public void deleteFMCollectInfo(FMCollectInfoEntity entity) {
        executeTask(() -> mDatabase.fmCollectInfoDao().delete(entity));
    }

    private final List<LiveData<List<NetRadioInfoEntity>>> mCollectedNetRadioSource = new ArrayList<>();

    /**
     * Get the internet radio info favorited by the user
     *
     * @param userId user's userId (UserEntity)
     */
    public MediatorLiveData<List<NetRadioListInfo>> getCollectedNetRadiosByUserId(int userId) {
        if (!mCollectedNetRadioSource.isEmpty()) {
            new Handler(Looper.getMainLooper()).post(() -> {
                LiveData<List<NetRadioInfoEntity>> lastSource = mCollectedNetRadioSource.get(0);
                mObservableNetRadioCollectInfo.removeSource(lastSource);
            });
        }
        LiveData<List<NetRadioInfoEntity>> source = mDatabase.netRadioInfoDao().getNetRadioInfoByUserId(userId);
        mCollectedNetRadioSource.add(source);
        mObservableNetRadioCollectInfo.addSource(source, Entities -> {
            ArrayList<NetRadioListInfo> list = new ArrayList<NetRadioListInfo>();
            for (NetRadioInfoEntity entity : Entities) {
                NetRadioListInfo info = new NetRadioListInfo();
                info.setId(entity.radioInfoId);
                info.setUuid(entity.uuid);
                info.setPlaceId(entity.placeId);
                info.setName(entity.name);
                info.setIcon(entity.icon);
                info.setStream(entity.stream);
                info.setCollectState(true);
                list.add(info);
            }
            mObservableNetRadioCollectInfo.setValue(list);
        });
        return mObservableNetRadioCollectInfo;
    }

    /**
     * Add an internet radio favorited by the user
     *
     * @param netRadioCollectAndUserEntity relationship table between user info and internet radio info
     * @param radioListInfo                internet radio info
     */
    public void insertNetRadioCollect(NetRadioCollectAndUserEntity netRadioCollectAndUserEntity,
                                      NetRadioListInfo radioListInfo, DataRepositoryCallback callback) {
        NetRadioInfoEntity netRadioInfoEntity = new NetRadioInfoEntity();
        netRadioInfoEntity.setCollectState(true);
        netRadioInfoEntity.setId(radioListInfo.getId());
        netRadioInfoEntity.setUuid(radioListInfo.getUuid());
        netRadioInfoEntity.setPlaceId(radioListInfo.getPlaceId());
        netRadioInfoEntity.setName(radioListInfo.getName());
        netRadioInfoEntity.setIcon(radioListInfo.getIcon());
        netRadioInfoEntity.setStream(radioListInfo.getStream());
        netRadioInfoEntity.setDescription(radioListInfo.getDescription());
        netRadioInfoEntity.setUpdateTime(radioListInfo.getUpdateTime());
        netRadioInfoEntity.setExplain(radioListInfo.getExplain());
        executeTask(() -> {
            List<NetRadioInfoEntity> list1 = mDatabase.netRadioInfoDao().getNetRadioInfoByRadioInfoId(netRadioInfoEntity.radioInfoId);
            if (list1.isEmpty()) {
                mDatabase.netRadioInfoDao().insertNetRadioInfo(netRadioInfoEntity);
            }
            List<NetRadioCollectAndUserEntity> list = mDatabase.netRadioInfoDao().getNetRadioCollectAndUserEntityByUserIdAndRadioInfoId(netRadioCollectAndUserEntity.userId, netRadioCollectAndUserEntity.radioInfoId);
            if (list.isEmpty()) {
                mDatabase.netRadioInfoDao().insertCollectAndUser(netRadioCollectAndUserEntity);
            }
        });
    }

    /**
     * Delete an internet radio favorite
     *
     * @param entity relationship table between user info and internet radio info
     */
    public void deleteNetRadioCollect(NetRadioCollectAndUserEntity entity) {
        executeTask(() -> mDatabase.netRadioInfoDao().deleteCollectByUserAndRadio(entity));
    }

    /**
     * Check whether the internet radio is already favorited
     *
     * @param entity relationship table between user info and internet radio info
     */
    public void checkNetRadioIsCollected(NetRadioCollectAndUserEntity entity, DataRepositoryCallback callback) {
        executeTask(() -> {
            List<NetRadioCollectAndUserEntity> list = mDatabase.netRadioInfoDao().getNetRadioCollectAndUserEntityByUserIdAndRadioInfoId(entity.userId, entity.radioInfoId);
            if (!list.isEmpty()) {
                callback.success();
            }
        });
    }

    /**
     * Query the internet radio playlist
     */
    public MutableLiveData<List<NetRadioListInfo>> getNetRadioPlayList() {
        MutableLiveData<List<NetRadioListInfo>> listMutableLiveData = new MutableLiveData<>();
        executeTask(() -> {
            List<NetRadioPlayInfoEntity> entitys = mDatabase.netRadioInfoDao().getAllNetRadioPlayInfo();
            List<NetRadioListInfo> listInfo = new ArrayList<>();
            if (!entitys.isEmpty()) {//Has playback history
                ArrayList<NetRadioListInfo> arrayList = new ArrayList<>();
                for (int i = 0; i < entitys.size(); i++) {
                    NetRadioPlayInfoEntity entity = entitys.get(i);
                    NetRadioListInfo info = new NetRadioListInfo();
                    info.setId(entity.radioInfoId);
                    info.setName(entity.getTitle());
                    info.setStream(entity.getUrl());
                    info.setIcon(entity.getCoverUrl());
                    info.setListType(entity.getListType());
                    info.setPosition(entity.getPosition());
                    info.setCollectStateLiveData(new MutableLiveData<>(entity.isCollect()));
                    arrayList.add(info);
                }
                listInfo = arrayList;
            }
            listMutableLiveData.postValue(listInfo);
        });
        return listMutableLiveData;
    }

    /**
     * Query the internet radio currently playing
     */
    public MutableLiveData<NetRadioListInfo> getCurrentNetRadioPlayInfo() {
        MutableLiveData<NetRadioListInfo> liveData = new MutableLiveData<>();
        executeTask(() -> {
            NetRadioPlayInfoEntity entity = mDatabase.netRadioInfoDao().getCurrentNetRadioPlayInfo(true);
            if (entity == null) return;
            NetRadioListInfo info = new NetRadioListInfo();
            info.setId(entity.radioInfoId);
            info.setName(entity.getTitle());
            info.setStream(entity.getUrl());
            info.setIcon(entity.getCoverUrl());
            info.setListType(entity.getListType());
            info.setPosition(entity.getPosition());
            info.setCollectStateLiveData(new MutableLiveData<>(entity.isCollect()));
            liveData.postValue(info);
        });
        return liveData;
    }

    /**
     * Save a new internet radio playlist
     *
     * @param playInfos internet radio list
     */
    public void saveNetRadioPlayList(List<NetRadioListInfo> playInfos, DataRepositoryCallback callback) {
        JL_Log.d(tag, "saveNetRadioPlayList", "playInfos : " + playInfos);
        executeTask(() -> {
            mDatabase.netRadioInfoDao().deleteAllNetRadioPlayInfo();
            if (playInfos == null) return;
            ArrayList<NetRadioPlayInfoEntity> netPlayInfoEntityList = new ArrayList<>();
            for (int i = 0; i < playInfos.size(); i++) {
                NetRadioListInfo radioInfo = playInfos.get(i);
                NetRadioPlayInfoEntity entity = new NetRadioPlayInfoEntity();
                entity.setRadioInfoId(radioInfo.getId());
                entity.setListType(radioInfo.getListType());
                entity.setId(i + 1);
                entity.setTitle(radioInfo.getName());
                entity.setUrl(radioInfo.getStream());
                entity.setCoverUrl(radioInfo.getIcon());
                entity.setPosition(radioInfo.getPosition());
                Boolean isCollect = false;
                if (radioInfo.getCollectStateLiveData() != null) {
                    isCollect = radioInfo.getCollectStateLiveData().getValue();
                }
                entity.setCollect(isCollect != null && isCollect);
                netPlayInfoEntityList.add(entity);
            }
            mDatabase.netRadioInfoDao().insertNetRadioPlayInfos(netPlayInfoEntityList);
            if (callback != null) {
                callback.success();
            }
        });
    }

    public void saveNetRadioCurrentPlayInfo(NetRadioListInfo currentPlayInfo, DataRepositoryCallback callback) {
        executeTask(() -> {
            if (currentPlayInfo == null) return;
            mDatabase.netRadioInfoDao().resetNetRadioPlayInfosSelected();
            NetRadioUpdateSelectData currentEntity = new NetRadioUpdateSelectData();
            currentEntity.setTitle(currentPlayInfo.getName());
            currentEntity.setSelected(true);
            ArrayList<NetRadioUpdateSelectData> list = new ArrayList<>();
            list.add(currentEntity);
            mDatabase.netRadioInfoDao().updateNetRadioPlayInfo(list);
            if (callback != null) {
                callback.success();
            }
        });
    }

    /**
     * Update playback state
     */
    public void updateNetRadioCurrentPlayInfo(List<NetRadioUpdateSelectData> entitys, DataRepositoryCallback callback) {
        if (entitys == null) return;
        executeTask(() -> {
            mDatabase.netRadioInfoDao().resetNetRadioPlayInfosSelected();
            mDatabase.netRadioInfoDao().updateNetRadioPlayInfo(entitys);
            if (callback != null) {
                callback.success();
            }
        });
    }

    private void executeTask(Runnable runnable) {
        if (null == runnable) return;
        ExecutorService service = mDatabase.getWeakExecutor();
        if (null == service || service.isShutdown()) {
            JL_Log.i(tag, "executeTask", "service is null.");
            return;
        }
        service.execute(runnable);
    }

    public interface DataRepositoryCallback {

        void success();

        void failed();
    }
}
