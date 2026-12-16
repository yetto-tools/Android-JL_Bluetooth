package com.jieli.btsmart.tool.translate.player;

/**
 * OnMusicStateCallback
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Music state callback
 * @since 2025/8/18
 */
public interface OnMusicStateCallback {

    /**
     * Playback started callback
     *
     * @param url      String unique identifier
     * @param duration int playback duration
     */
    void onStart(String url, int duration);

    /**
     * Playback progress callback
     *
     * @param url      String unique identifier
     * @param position int progress
     */
    void onProgress(String url, int position);

    /**
     * Playback ended callback
     *
     * @param url String unique identifier
     */
    void onCompletion(String url);

    /**
     * Playback error callback
     *
     * @param url     String unique identifier
     * @param code    int error code
     * @param message String error description
     */
    void onError(String url, int code, String message);
}
