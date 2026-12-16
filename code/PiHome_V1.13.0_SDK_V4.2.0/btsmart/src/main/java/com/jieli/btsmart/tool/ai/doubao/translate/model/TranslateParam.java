package com.jieli.btsmart.tool.ai.doubao.translate.model;

import androidx.annotation.NonNull;

import com.jieli.btsmart.data.model.translation.RoleInfo;
import com.jieli.btsmart.data.model.translation.TranslationRecord;

import java.util.Random;

/**
 * TranslationParam
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Translation parameters
 * @since 2025/9/4
 */
public abstract class TranslateParam {

    /**
     * Translation audio-stream mode
     */
    public static final int WAY_AUDIO_STREAM = 1;
    /**
     * Text translation mode
     */
    public static final int WAY_TEXT = 2;

    /**
     * Device address
     */
    @NonNull
    private final String mac;
    /**
     * Role info
     */
    @NonNull
    private final RoleInfo roleInfo;
    /**
     * Whether the record ID auto-increments
     */
    private final boolean isIdAutoInc;
    /**
     * Record ID
     */
    private int recordId;
    /**
     * Translation record
     */
    private TranslationRecord translationRecord;
    /**
     * Saved record ID
     */
    private int saveRecordId = -1;


    public TranslateParam(@NonNull String mac, @NonNull RoleInfo roleInfo, boolean isIdAutoInc, int recordId) {
        this.mac = mac;
        this.roleInfo = roleInfo;
        this.isIdAutoInc = isIdAutoInc;
        if (recordId < 0) {
            this.recordId = new Random().nextInt(256);
        } else {
            this.recordId = recordId;
        }
    }

    /**
     * Get translation mode
     *
     * @return int translation mode
     */
    public abstract int getTranslationWay();

    @NonNull
    public String getMac() {
        return mac;
    }

    @NonNull
    public RoleInfo getRoleInfo() {
        return roleInfo;
    }

    public boolean isIdAutoInc() {
        return isIdAutoInc;
    }

    public int getRecordId() {
        return recordId;
    }

    public int getNextRecordId() {
        int id = recordId;
        if (isIdAutoInc) {
            id++;
            id = id % 65536;
            recordId = id;
        }
        return id;
    }

    public TranslationRecord getTranslationRecord() {
        return translationRecord;
    }

    public void setTranslationRecord(TranslationRecord translationRecord) {
        this.translationRecord = translationRecord;
    }

    public int getSaveRecordId() {
        return saveRecordId;
    }

    public void setSaveRecordId(int saveRecordId) {
        this.saveRecordId = saveRecordId;
    }

    public boolean isSaveRecord() {
        if (null == translationRecord) return false;
        return translationRecord.getId() == saveRecordId;
    }

    @Override
    public String toString() {
        return "TranslationParam{" +
                "mac='" + mac + '\'' +
                ", roleInfo=" + roleInfo +
                ", translationWay=" + getTranslationWay() +
                ", isIdAutoInc=" + isIdAutoInc +
                ", recordId=" + recordId +
                ",\n translationRecord=" + translationRecord +
                ", saveRecordId=" + saveRecordId +
                '}';
    }
}
