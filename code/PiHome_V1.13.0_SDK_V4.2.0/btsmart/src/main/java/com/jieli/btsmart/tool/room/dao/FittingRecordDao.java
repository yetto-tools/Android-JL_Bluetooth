package com.jieli.btsmart.tool.room.dao;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.jieli.btsmart.tool.room.entity.HearingAidFittingRecordEntity;

import java.util.List;

/**
 * @ClassName: FittingRecordDao
 * @Description: Fitting record - DAO
 * @Author: ZhangHuanMing
 * @CreateDate: 2022/6/27 16:40
 */
@Dao
public interface FittingRecordDao {
    /**
     * Query all fitting records
     */
    @Transaction
    @Query("SELECT * FROM tb_fitting_record")
    List<HearingAidFittingRecordEntity> getAllFittingRecord();

    /**
     * Query fitting records
     */
    @Transaction
    @Query("SELECT * FROM tb_fitting_record WHERE recordKey = :keyStr ORDER BY time DESC")
    LiveData<List<HearingAidFittingRecordEntity>> getFittingRecords(String keyStr);

    /**
     * Find a fitting record by id
     */
    @Transaction
    @Query("SELECT * FROM tb_fitting_record WHERE id = :id ORDER BY time DESC")
    HearingAidFittingRecordEntity getFittingRecord(int id);

    /**
     * Add a fitting record
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    public void insertFittingRecord(HearingAidFittingRecordEntity... entities);

    /**
     * Modify a fitting record
     */
    @Update(onConflict = OnConflictStrategy.REPLACE)
    public void updateFittingRecord(HearingAidFittingRecordEntity... entities);

    /**
     * Delete a fitting record
     */
    @Delete()
    public void deleteFittingRecord(HearingAidFittingRecordEntity... entities);
}
