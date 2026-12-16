package com.jieli.btsmart.ui.widget.visualizer.record.data;

/**
 * StartState
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Start state
 * @since 2025/7/9
 */
public class StartState extends State {
    /**
     * Sample rate
     */
    private final int sampleRate;
    /**
     * Channel count
     */
    private final int channelNum;
    /**
     * Encoding format
     */
    private final int encoding;

    public StartState(int sampleRate, int channelNum, int encoding) {
        super(STATE_START);
        this.sampleRate = sampleRate;
        this.channelNum = channelNum;
        this.encoding = encoding;
    }


    public int getSampleRate() {
        return sampleRate;
    }

    public int getChannelNum() {
        return channelNum;
    }

    public int getEncoding() {
        return encoding;
    }

    @Override
    public String toString() {
        return "StartState{" +
                "sampleRate=" + sampleRate +
                ", channelNum=" + channelNum +
                ", encoding=" + encoding +
                '}';
    }
}
