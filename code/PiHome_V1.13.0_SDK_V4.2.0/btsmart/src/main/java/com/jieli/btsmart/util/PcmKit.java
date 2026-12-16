package com.jieli.btsmart.util;

import android.media.AudioFormat;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.Arrays;

/**
 * PcmKit
 *
 * @author zhongzhuocheng
 * email: zhongzhuocheng@zh-jieli.com
 * create: 2025/12/26
 * note: PCM utility
 */
public class PcmKit {


    /**
     * Split stereo PCM data (default PCM_16Bit)
     *
     * @param pcmData byte[] stereo PCM data
     * @return byte[] stereo PCM data
     * <p>
     *     Always a list of 2 ByteArrays: the first is the left channel, the second is the right channel
     * </p>
     */
    public static byte[][] splitStereoPcmData(byte[] pcmData) {
        return splitStereoPcmData(pcmData, AudioFormat.ENCODING_PCM_16BIT);
    }

    /**
     * Split stereo PCM data
     *
     * @param pcmData byte[] stereo PCM data
     * @param bitRate int bit depth
     * @return byte[][] data list
     * <p>
     *     Always a list of 2 ByteArrays: the first is the left channel, the second is the right channel
     * </p>
     */
    public static byte[][] splitStereoPcmData(byte[] pcmData, int bitRate) {
        if (null == pcmData || pcmData.length < bitRate * 2) return new byte[2][0];
        ByteArrayOutputStream leftData = new ByteArrayOutputStream();
        ByteArrayOutputStream rightData = new ByteArrayOutputStream();
        ByteBuffer dataBuf = ByteBuffer.wrap(pcmData);
        byte[] buf = new byte[bitRate * 2];
        try {
            while (dataBuf.remaining() >= buf.length) {
                dataBuf.get(buf);
                leftData.write(Arrays.copyOfRange(buf, 0, bitRate));
                rightData.write(Arrays.copyOfRange(buf, bitRate, bitRate * 2));
            }
        } catch (IOException ignore) {
        }
        return new byte[][]{
                leftData.toByteArray(),
                rightData.toByteArray()
        };
    }

}
