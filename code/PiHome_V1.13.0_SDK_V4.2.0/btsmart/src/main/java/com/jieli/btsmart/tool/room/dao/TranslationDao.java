package com.jieli.btsmart.tool.room.dao;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;
import androidx.room.Update;

import com.jieli.btsmart.data.model.translation.TranslationRecord;
import com.jieli.btsmart.data.model.translation.TranslationSession;
import com.jieli.btsmart.data.model.translation.TranslationSessionRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * TranslationDao
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Translation record database operations
 * @since 2025/6/9
 */
@Dao
public interface TranslationDao {

    /**
     * Insert translation meeting info
     *
     * @param session TranslationSession translation meeting info
     * @return int inserted record ID
     */
    @Insert(entity = TranslationSession.class, onConflict = OnConflictStrategy.REPLACE)
    Long insertTranslationSession(TranslationSession session);

    /**
     * Delete translation meeting info
     *
     * @param session TranslationSession translation meeting info
     * @return int number of rows
     */
    @Delete(entity = TranslationSession.class)
    int deleteTranslationSession(TranslationSession session);

    /**
     * Delete translation meeting info by meeting ID
     *
     * @param id int translation meeting ID
     * @return int number of rows
     */
    @Query("DELETE FROM TranslationSession WHERE id = :id")
    int deleteTranslationSessionById(int id);

    /**
     * Update translation meeting info
     *
     * @param session TranslationSession translation meeting info
     * @return int number of rows
     */
    @Update(entity = TranslationSession.class)
    int updateTranslationSession(TranslationSession session);

    /**
     * Query translation meeting info by meeting ID
     *
     * @param id int meeting ID
     * @return TranslationSession translation meeting info
     */
    @Query("SELECT * FROM TranslationSession WHERE id = :id LIMIT 1")
    TranslationSession queryTranslationSessionById(int id);

    /**
     * Query meeting info for all translation modes within a given time range
     *
     * @param startTime long start timestamp
     * @param endTime   long end timestamp
     * @return List\<TranslationSession\> translation meeting info list
     */
    @Transaction
    @Query("SELECT * FROM TranslationSession WHERE startTime >= :startTime AND endTime <= :endTime ORDER BY startTime DESC")
    List<TranslationSession> queryTranslationSessionsByTime(long startTime, long endTime);

    /**
     * Query meeting info for a specific translation mode within a given time range
     *
     * @param mode      int   translation mode
     * @param startTime long  start timestamp
     * @param endTime   long  end timestamp
     * @return List\<TranslationSession\> translation meeting info list
     */
    @Transaction
    @Query("SELECT * FROM TranslationSession WHERE translationMode = :mode and startTime >= :startTime AND endTime <= :endTime ORDER BY startTime DESC")
    List<TranslationSession> queryTranslationSessionsByTime(int mode, long startTime, long endTime);

    /**
     * Insert translation record
     *
     * @param record TranslationRecord translation record
     * @return int inserted record ID
     */
    @Insert(entity = TranslationRecord.class, onConflict = OnConflictStrategy.REPLACE)
    Long insertTranslationRecord(TranslationRecord record);

    /**
     * Delete translation record
     *
     * @param record TranslationRecord translation record
     * @return int number of rows
     */
    @Delete(entity = TranslationRecord.class)
    int deleteTranslationRecord(TranslationRecord record);

    /**
     * Delete all translation records for the given meeting ID
     *
     * @param sessionId int meeting ID
     * @return int number of rows
     */
    @Query("DELETE FROM TranslationRecord WHERE sessionId = :sessionId")
    int deleteRecordListBySessionId(int sessionId);

    /**
     * Update translation record
     *
     * @param record TranslationRecord translation record
     * @return int number of rows
     */
    @Update(entity = TranslationRecord.class)
    int updateTranslationRecord(TranslationRecord record);

    /**
     * Query translation record by record ID
     *
     * @param recordId int translation record ID
     * @return TranslationRecord translation record
     */
    @Query("SELECT * FROM translationrecord WHERE id = :recordId LIMIT 1")
    TranslationRecord queryTranslationRecordById(int recordId);

    /**
     * Query translation records by meeting ID
     *
     * @param sessionId int meeting ID
     * @return List\<TranslationRecord\> translation record list
     */
    @Transaction
    @Query("SELECT * FROM translationrecord WHERE sessionId = :sessionId ORDER BY updateTime ASC")
    List<TranslationRecord> queryTranslationRecordBySessionId(int sessionId);

    /**
     * Query translation records by meeting ID (take N items)
     *
     * @param sessionId int meeting ID
     * @param limit     int item limit
     * @return List\<TranslationRecord\> translation record list
     */
    @Transaction
    @Query("SELECT * FROM translationrecord WHERE sessionId = :sessionId ORDER BY updateTime ASC LIMIT :limit")
    List<TranslationRecord> queryTranslationRecordBySessionId(int sessionId, int limit);

    /**
     * Delete translation records and meeting info by meeting ID
     *
     * @param sessionId int meeting ID
     * @return boolean result
     */
    @Transaction
    default boolean deleteSessionAndRecordBySessionId(int sessionId) {
        deleteRecordListBySessionId(sessionId); //Delete all translation records
        int count = deleteTranslationSessionById(sessionId); //Delete meeting info
        return count > 0;
    }

    /**
     * Query the complete translation meeting record by meeting ID
     *
     * @param sessionId int meeting ID
     * @return TranslationSessionRecord translation meeting record
     */
    @Transaction
    default TranslationSessionRecord querySessionRecordBySessionId(int sessionId) {
        TranslationSession session = queryTranslationSessionById(sessionId);
        if (null == session) return null;
        List<TranslationRecord> records = queryTranslationRecordBySessionId(sessionId);
        if (null == records) {
            records = new ArrayList<>();
        }
        return new TranslationSessionRecord(session, records);
    }

    /**
     * Query meeting records for a specific translation mode within a given time range
     *
     * @param mode             int translation mode<p> -1 means all translation modes</p>
     * @param startTime        long start timestamp
     * @param endTime          long end timestamp
     * @param limitRecordCount int limit on the number of translation records<p>a value greater than 0 limits the count; otherwise there is no limit</p>
     * @return List\<TranslationSessionRecord\> meeting record list
     */
    @Transaction
    default List<TranslationSessionRecord> querySessionRecordListByTime(int mode, long startTime, long endTime, int limitRecordCount) {
        if (startTime > endTime) return new ArrayList<>();
        List<TranslationSession> sessions;
        if (mode == -1) {
            sessions = queryTranslationSessionsByTime(startTime, endTime);
        } else {
            sessions = queryTranslationSessionsByTime(mode, startTime, endTime);
        }
        if (null == sessions || sessions.isEmpty()) return new ArrayList<>(); //Missing meeting record
        List<TranslationSessionRecord> list = new ArrayList<>();
        for (TranslationSession session : sessions) {
            List<TranslationRecord> records;
            if (limitRecordCount > 0) {
                records = queryTranslationRecordBySessionId(session.getId(), limitRecordCount);
            } else {
                records = queryTranslationRecordBySessionId(session.getId());
            }
            if (null == records || records.isEmpty()) continue; //Missing valid record
            list.add(new TranslationSessionRecord(session, records));
        }
        return list;
    }
}
