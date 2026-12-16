package com.jieli.btsmart.tool.translate.player;

import androidx.annotation.NonNull;

import com.jieli.btsmart.data.model.translation.TranslationRecord;
import com.jieli.btsmart.data.model.translation.TranslationSessionRecord;

/**
 * OnPlayerStateCallback
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Player state callback
 * @since 2025/8/19
 */
public interface OnPlayerStateCallback {
    /**
     * Meeting record changed callback
     *
     * @param record TranslationSessionRecord meeting record
     */
    void onSessionRecordChange(@NonNull TranslationSessionRecord record);

    /**
     * Playback started callback
     */
    void onStart();

    /**
     * Player state changed callback
     *
     * @param state int player state
     */
    void onStateChange(int state);

    /**
     * Playback progress callback
     *
     * @param progress int progress
     */
    void onProgress(int progress);

    /**
     * Callback: translation record currently playing
     *
     * @param index  int index number
     * @param record TranslationRecord playback record
     */
    void onTranslationRecord(int index, @NonNull TranslationRecord record);

    /**
     * Playback error callback
     *
     * @param index   int index number
     * @param type    int playback type
     * @param code    int error code
     * @param message String error description
     */
    void onError(int index, int type, int code, String message);

    /**
     * Playback ended callback
     *
     * @param result int result code
     */
    void onStop(int result);
}
