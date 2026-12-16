package com.jieli.btsmart.tool.ai.doubao.tts;

import com.jieli.bluetooth.bean.translation.TranslationResult;
import com.jieli.btsmart.tool.ai.doubao.tts.model.TtsRequest;

/**
 * OnTtsResultCallback
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc TTS result callback
 * @since 2025/6/30
 */
public interface OnTtsResultCallback {

    /**
     * Speech synthesis started callback
     */
    void onStart();

    /**
     * Speech synthesis ended callback
     *
     * @param result    TranslationResult translation result
     * @param filePaths String[] output file paths
     *                  <p>
     *                      String[0] --- translated-text WAV file path<br/>
     *                      String[1] --- translated-text BIN file path<br/>
     *                      String[2] --- source-text WAV file path
     *                      </p>
     */
    void onStop(TranslationResult result, String[] filePaths);

    /**
     * Speech synthesis failed callback
     *
     * @param result  TranslationResult translation result
     * @param code    int error code
     * @param message String error description
     */
    void onError(TranslationResult result, int code, String message);
}
