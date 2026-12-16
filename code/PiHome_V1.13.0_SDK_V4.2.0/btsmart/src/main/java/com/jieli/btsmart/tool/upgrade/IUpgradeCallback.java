package com.jieli.btsmart.tool.upgrade;

import com.jieli.bluetooth.bean.base.BaseError;

/**
 * Upgrade flow callbacks
 *
 * @author zqjasonZhong
 * @date 2018/12/24
 */
public interface IUpgradeCallback {


    /**
     * OTA started
     */
    void onStartOTA();

    /**
     * Progress callback
     *
     * @param type type <p>parameter: 0 - data verification, 1 - data transfer</p>
     * @param progress progress
     */
    void onProgress(int type, float progress);

    /**
     *  OTA ended
     */
    void onStopOTA();

    /**
     * OTA cancelled
     */
    void onCancelOTA();

    /**
     * OTA failed
     *
     * @param error error info
     */
    void onError(BaseError error);
}
