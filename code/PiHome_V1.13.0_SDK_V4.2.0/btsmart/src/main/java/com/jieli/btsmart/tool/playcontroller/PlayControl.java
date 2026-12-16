package com.jieli.btsmart.tool.playcontroller;

import com.jieli.audio.media_player.JL_PlayMode;

/**
 * Created by chensenhua on 2018/1/17.
 * Playback control interface
 */

public interface PlayControl {

    /**
     * Play next track
     */
    void playNext();

    /**
     * Play previous track
     */
    void playPre();


    /**
     * Play
     */
    void play();

    /**
     * Pause
     */
    void pause();

    /**
     * Pause or play
     */
    void playOrPause();

    /**
     * Volume setting
     *
     * @param value: volume value
     */
    void setVolume(int value);

    /**
     * Increase volume, voice control
     */
    void volumeUp();


    /**
     * Decrease volume, voice control
     */
    void volumeDown();

    /**
     * Decrease volume, manual control
     */
    void volumeDownByHand();

    /**
     * Increase volume, manual control
     */
    void volumeUpByHand();

    /**
     * Set playback mode
     *
     * @param playmode
     */

    void setPlaymode(JL_PlayMode playmode);

    /**
     * Set to the next playback mode
     */
    void setNextPlaymode();

    /**
     * Set state callback
     *
     * @param callback
     */
    void setPlayControlCallback(PlayControlCallback callback);

    /**
     * Sync the current state
     */
    void refresh();

    /**
     * Release resources
     */
    void release();

    /**
     * Adjust playback progress
     *
     * @param position
     */
    void seekTo(int position);

    /**
     * Check playback state
     *
     * @return
     */
    boolean isPlay();

    /**
     * Call this to start progress callbacks
     */

    void onStart();

    /**
     * Call this to stop progress callbacks
     */

    void onPause();


}
