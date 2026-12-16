package com.jieli.btsmart.ui.widget.visualizer.record.data;

/**
 * State
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Recording state
 * @since 2025/7/9
 */
public class State {
    /**
     * Idle state
     */
    public static final int STATE_IDLE = 0;
    /**
     * Start state
     */
    public static final int STATE_START = 1;
    /**
     * Work state
     */
    public static final int STATE_WORKING = 2;


    /**
     * State
     */
    private final int state;

    public State(int state) {
        this.state = state;
    }

    public int getState() {
        return state;
    }

    @Override
    public String toString() {
        return "RecordState{" +
                "state=" + state +
                '}';
    }
}
