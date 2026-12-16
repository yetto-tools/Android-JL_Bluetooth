package com.jieli.btsmart.data.model.translation.ai_auth;

import com.google.gson.JsonSyntaxException;
import com.jieli.btsmart.tool.ai.doubao.basic.AIConfig;

import java.util.Calendar;

/**
 * AIAuthMessage
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc AI authentication info
 * @since 2025/9/15
 */
public class AIAuthMessage {

    /**
     * Doubao (Volcano Engine) large model
     */
    public static final String PLATFORM_DOUBAO = "doubao";
    /**
     * Validity period --- 7 days
     */
    public static final long VALIDITY = 3600 * 24 * 7L;

    /**
     * Platform
     */
    private String platform;
    /**
     * Translation feature authentication info
     */
    private String translation;
    /**
     * TTS feature authentication info
     */
    private String tts;
    /**
     * Update timestamp
     * <p>
     * Unit: milliseconds
     */
    private long updateTime;
    /**
     * Validity period
     * <p>
     * Unit: seconds
     */
    private long validity;

    public AIAuthMessage(String translation, String tts, long updateTime) {
        this(PLATFORM_DOUBAO, translation, tts, updateTime, VALIDITY);
    }

    public AIAuthMessage(String platform, String translation, String tts, long updateTime, long validity) {
        this.platform = platform;
        this.translation = translation;
        this.tts = tts;
        this.updateTime = updateTime;
        this.validity = validity;
    }

    public String getPlatform() {
        return platform;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public String getTranslation() {
        return translation;
    }

    public void setTranslation(String translation) {
        this.translation = translation;
    }

    public String getTts() {
        return tts;
    }

    public void setTts(String tts) {
        this.tts = tts;
    }

    public long getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(long updateTime) {
        this.updateTime = updateTime;
    }

    public long getValidity() {
        return validity;
    }

    public void setValidity(long validity) {
        this.validity = validity;
    }

    public boolean isValid() {
        long validityTime = updateTime + validity * 1000;
        long currentTime = Calendar.getInstance().getTimeInMillis();
        return currentTime <= validityTime;
    }

    public DoubaoTranslationMessage getDoubaoTranslationMessage() {
        if (null == translation || translation.isEmpty() || !PLATFORM_DOUBAO.equals(platform))
            return null;
        try {
            return AIConfig.gson.fromJson(translation, DoubaoTranslationMessage.class);
        } catch (JsonSyntaxException ignored) {

        }
        return null;
    }

    public DoubaoTTSMessage getDoubaoTTSMessage() {
        if (null == tts || tts.isEmpty() || !PLATFORM_DOUBAO.equals(platform)) return null;
        try {
            return AIConfig.gson.fromJson(tts, DoubaoTTSMessage.class);
        } catch (JsonSyntaxException ignored) {

        }
        return null;
    }

    @Override
    public String toString() {
        return AIConfig.gson.toJson(this);
    }
}
