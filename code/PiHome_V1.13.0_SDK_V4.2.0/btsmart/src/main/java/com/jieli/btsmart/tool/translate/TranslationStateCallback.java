package com.jieli.btsmart.tool.translate;

import com.jieli.btsmart.tool.ai.doubao.translate.OnTranslateResultCallback;

/**
 * TranslationStateCallback
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Translation event callback
 * @since 2025/7/31
 */
public interface TranslationStateCallback extends OnTranslateResultCallback {

    /**
     * Translation state callback
     *
     * @param state TranslateState translation state
     */
    void onTranslateState(TranslateState state);

}
