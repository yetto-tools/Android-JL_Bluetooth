package com.jieli.btsmart.tool.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.RoomWarnings;
import androidx.room.Transaction;
import androidx.room.Update;

import com.jieli.btsmart.tool.room.NetRadioUpdateSelectData;
import com.jieli.btsmart.tool.room.entity.NetRadioCollectAndUserEntity;
import com.jieli.btsmart.tool.room.entity.NetRadioInfoEntity;
import com.jieli.btsmart.tool.room.entity.NetRadioPlayInfoEntity;
import com.jieli.btsmart.tool.room.entity.UserWithRadioList;

import java.util.List;

/**
 * @author : HuanMing
 * @e-mail :
 * @date : 2020/7/9 16:57
 * @desc :
 */
@Dao
public interface NetRadioInfoDao {
    /**
     * Query all users
     */
    @Transaction
    @Query("SELECT * FROM UserEntity")
    List<UserWithRadioList> getUserWithRadioList();

    /**
     * Query a single user (returns LiveData)
     */
    @Transaction
    @Query("SELECT * FROM UserEntity WHERE userId =:userId")
    LiveData<List<UserWithRadioList>> getUserWithRadioListByUserId(int userId);

    /**
     * Query a single user (returns a List)
     */
    @Transaction
    @Query("SELECT * FROM UserEntity WHERE userId =:userId")
    List<UserWithRadioList> getUserWithRadiosByUserId(int userId);

    /**
     * Query radio info by radioId
     */
    @SuppressWarnings(RoomWarnings.CURSOR_MISMATCH)
    @Query("SELECT * FROM NetRadioInfoEntity WHERE radioInfoId =:radioInfoId")
//Here, SELECT radioInfoId FROM NetRadioInfoEntity WHERE radioInfoId =:radioInfoId is used; the returned value is List<String> getNetRadioInfoByRadioInfoId(String radioInfoId);
    List<NetRadioInfoEntity> getNetRadioInfoByRadioInfoId(String radioInfoId);


    /**
     * Get internet radio favorite by userId AND radioId
     */
    @Query("SELECT * FROM NetRadioCollectAndUserEntity WHERE userId =:userId AND radioInfoId =:radioInfoId")
    List<NetRadioCollectAndUserEntity> getNetRadioCollectAndUserEntityByUserIdAndRadioInfoId(int userId, String radioInfoId);

    /**
     * Get the user's favorites list
     */
    @SuppressWarnings(RoomWarnings.CURSOR_MISMATCH)
    @Query("SELECT *  FROM (SELECT NetRadioInfoEntity.* , UserEntity.*  FROM NetRadioCollectAndUserEntity LEFT JOIN NetRadioInfoEntity ON NetRadioCollectAndUserEntity.radioInfoId = NetRadioInfoEntity.radioInfoId LEFT JOIN UserEntity ON NetRadioCollectAndUserEntity.userId = UserEntity.userId )a WHERE a.userId=:userId")
    LiveData<List<NetRadioInfoEntity>> getNetRadioInfoByUserId(int userId);

    /**
     * Insert favorite relation info
     */
    @Insert()
    void insertCollectAndUser(NetRadioCollectAndUserEntity entity);

    /**
     * Delete favorite relation info
     */
    @Delete()
    void deleteCollectByUserAndRadio(NetRadioCollectAndUserEntity entity);

    /**
     * Insert radio favorite info
     */
    @Insert()
    void insertNetRadioInfo(NetRadioInfoEntity entity);

    /**
     * Query the internet radio playlist
     */
    @Query("SELECT * FROM NetRadioPlayInfoEntity")
    List<NetRadioPlayInfoEntity> getAllNetRadioPlayInfo();

    /**
     * Query the internet radio currently playing
     */
    @Query("SELECT * FROM NetRadioPlayInfoEntity WHERE selected =:play LIMIT 1")
    NetRadioPlayInfoEntity getCurrentNetRadioPlayInfo(boolean play);

    /**
     * Delete internet radio playlist
     */
    @Delete(entity = NetRadioPlayInfoEntity.class)
    void deleteNetRadioPlayInfo(List<NetRadioPlayInfoEntity> entitys);

    @Query("DELETE FROM NetRadioPlayInfoEntity")
    void deleteAllNetRadioPlayInfo();

    /**
     * Add internet radio playlist
     */
    @Insert(entity = NetRadioPlayInfoEntity.class, onConflict = OnConflictStrategy.REPLACE)
    void insertNetRadioPlayInfos(List<NetRadioPlayInfoEntity> entitys);

    /**
     * Update internet radio playlist
     */
    @Update(entity = NetRadioPlayInfoEntity.class)
    void updateNetRadioPlayInfo(List<NetRadioUpdateSelectData> entitys);

    @Query("UPDATE NetRadioPlayInfoEntity set selected = 0")
    void resetNetRadioPlayInfosSelected();

}
