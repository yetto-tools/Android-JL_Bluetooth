package com.jieli.btsmart.data.model.bluetooth;

import androidx.annotation.NonNull;

/**
 * Player mode info
 */
public class PlayModeInfo {
    private int playMode; //Playback mode

    public PlayModeInfo(int playMode) {
        setPlayMode(playMode);
    }

    public int getPlayMode() {
        return playMode;
    }

    public void setPlayMode(int playMode) {
        this.playMode = playMode;
    }
    @NonNull
    @Override
    public String toString() {
        return "PlayModeInfo{" +
                "playMode=" + playMode +
                '}';
    }
}
