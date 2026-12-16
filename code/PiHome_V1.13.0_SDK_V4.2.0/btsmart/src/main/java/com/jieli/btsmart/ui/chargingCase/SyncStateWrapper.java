package com.jieli.btsmart.ui.chargingCase;

/**
 * SyncStateWrapper
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Wrapper for syncing device resource state
 * @since 2025/2/14
 */
class SyncStateWrapper {
    /**
     * Whether syncing is in progress
     */
    private boolean isSyncing = false;
    /**
     * Whether to skip screen brightness
     */
    private boolean isSkipBrightness = false;
    /**
     * Whether to skip the current screensaver
     */
    private boolean isSkipCurrentScreenSaver = false;
    /**
     * Whether to skip the current boot animation
     */
    private boolean isSkipCurrentBootAnim = false;
    /**
     * Whether to skip the wallpaper
     */
    private boolean isSkipWallpaper = false;

    public boolean isSyncing() {
        return isSyncing;
    }

    public SyncStateWrapper setSyncing(boolean syncing) {
        isSyncing = syncing;
        return this;
    }

    public boolean isSkipBrightness() {
        return isSkipBrightness;
    }

    public SyncStateWrapper setSkipBrightness(boolean skipBrightness) {
        isSkipBrightness = skipBrightness;
        return this;
    }

    public boolean isSkipCurrentScreenSaver() {
        return isSkipCurrentScreenSaver;
    }

    public SyncStateWrapper setSkipCurrentScreenSaver(boolean skipCurrentScreenSaver) {
        isSkipCurrentScreenSaver = skipCurrentScreenSaver;
        return this;
    }

    public boolean isSkipCurrentBootAnim() {
        return isSkipCurrentBootAnim;
    }

    public SyncStateWrapper setSkipCurrentBootAnim(boolean skipCurrentBootAnim) {
        isSkipCurrentBootAnim = skipCurrentBootAnim;
        return this;
    }

    public boolean isSkipWallpaper() {
        return isSkipWallpaper;
    }

    public SyncStateWrapper setSkipWallpaper(boolean skipWallpaper) {
        isSkipWallpaper = skipWallpaper;
        return this;
    }

    public void reset() {
        setSyncing(false)
                .setSkipBrightness(false)
                .setSkipCurrentScreenSaver(false)
                .setSkipBrightness(false)
                .setSkipWallpaper(false);
    }

    @Override
    public String toString() {
        return "SyncStateWrapper{" +
                "isSyncing=" + isSyncing +
                ", isSkipBrightness=" + isSkipBrightness +
                ", isSkipCurrentScreenSaver=" + isSkipCurrentScreenSaver +
                ", isSkipCurrentBootAnim=" + isSkipCurrentBootAnim +
                ", isSkipWallpaper=" + isSkipWallpaper +
                '}';
    }
}
