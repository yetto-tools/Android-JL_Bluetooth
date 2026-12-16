package com.jieli.btsmart.tool.ai.doubao.translate;

import androidx.annotation.NonNull;

import com.jieli.bluetooth.interfaces.rcsp.translation.AITranslationCallback;
import com.jieli.btsmart.data.model.translation.TranslationRecord;

/**
 * OnTranslateResultCallback
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Translation result callback
 * @since 2025/8/11
 */
public interface OnTranslateResultCallback extends AITranslationCallback {
    /**
     * Translation record callback
     *
     * @param record TranslationRecord translation record
     */
    void onTranslateRecord(@NonNull TranslationRecord record);
}
