package com.jieli.btsmart.demo;

import com.jieli.lib.gif.GifConverter;
import com.jieli.lib.gif.model.GifBin;

/**
 * GifDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc GIF encoding example code
 * @since 2024/6/21
 */
public class GifDemo {


    public void gif2Bin(String inputPath, String outputPath) {
        GifConverter converter = GifConverter.getInstance();
        //inputPath : input file path (GIF file)
        //outputPath : output file path (BIN file)
        //mode: encoding mode
        // - GifConverter.MODE_LOW_COMPRESSION_RATE: low compression ratio
        // - GifConverter.MODE_MEDIUM_COMPRESSION_RATE: medium compression ratio
        // - GifConverter.MODE_HIGH_COMPRESSION_RATE : high compression ratio
        converter.gif2BinAsync(inputPath, outputPath, GifConverter.MODE_LOW_COMPRESSION_RATE, new GifConverter.ResultCallback<GifBin>() {
            @Override
            public void onSuccess(GifBin gifBin) {
                //Transcoding succeeded
                //gifBin --- GIF info
            }

            @Override
            public void onError(int code, String message) {
                //Transcoding failed
                //code --- error code
                //message --- description info
            }
        });
    }
}
