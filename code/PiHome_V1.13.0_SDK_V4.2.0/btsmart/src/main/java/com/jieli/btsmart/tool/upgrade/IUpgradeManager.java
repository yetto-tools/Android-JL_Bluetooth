package com.jieli.btsmart.tool.upgrade;

/**
 * Upgrade management module interface
 *
 * @author zqjasonZhong
 * @date 2018/12/24
 */
public interface IUpgradeManager {

    @SuppressWarnings("EmptyMethod")
    void configure();

    void startOTA(IUpgradeCallback callback);

    void cancelOTA();

    void release();
}
