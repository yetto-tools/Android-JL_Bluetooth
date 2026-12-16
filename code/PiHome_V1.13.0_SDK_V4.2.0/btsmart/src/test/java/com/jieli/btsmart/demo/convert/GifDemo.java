package com.jieli.btsmart.demo.convert;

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
class GifDemo {

    /**
     * GIF conversion
     * <p>
     *   Legacy interface<br/>
     *   Default is the JL701N chip, JL UI format
     *</p>
     */
    public void gif2Bin() {
        //Get the GIF transcoder object
        GifConverter converter = GifConverter.getInstance();
        //inputPath : input file path (GIF file)
        String inputPath = "input file path (GIF file)";
        //outputPath : output file path (BIN file)
        String outputPath = "output file path (BIN file)";
        //mode: encoding mode
        int mode = GifConverter.MODE_LOW_COMPRESSION_RATE; //Low compression ratio is recommended
        // - GifConverter.MODE_LOW_COMPRESSION_RATE: low compression ratio
        // - GifConverter.MODE_MEDIUM_COMPRESSION_RATE: medium compression ratio
        // - GifConverter.MODE_HIGH_COMPRESSION_RATE : high compression ratio
        //Run the GIF transcoding feature
        converter.gif2BinAsync(inputPath, outputPath, mode, new GifConverter.ResultCallback<GifBin>() {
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

    public void gif2BinNew() {
        //Get the GIF transcoder object
        GifConverter converter = GifConverter.getInstance();
        //inputPath : input file path (GIF file)
        String inputPath = "input file path (GIF file)";
        //outputPath : output file path (BIN file)
        String outputPath = "output file path (BIN file)";
        //mode: encoding mode
        int mode = GifConverter.MODE_LOW_COMPRESSION_RATE; //Low compression ratio is recommended
        // - GifConverter.MODE_LOW_COMPRESSION_RATE: low compression ratio
        // - GifConverter.MODE_MEDIUM_COMPRESSION_RATE: medium compression ratio
        // - GifConverter.MODE_HIGH_COMPRESSION_RATE : high compression ratio
        //Added in V1.2.0+; default: GifConverter.CHIP_701N
        int chip = GifConverter.CHIP_707N; //Choose the algorithm based on the firmware chip
        // - GifConverter.CHIP_701N : JL701N series chips
        // - GifConverter.CHIP_707N : JL707N series chips
        //Added in V1.3.0+; default: true
        boolean isPacketJLUI = true; //Whether to package into JL UI format; false means raw data
        //Run the GIF transcoding feature
        converter.gif2BinAsync(inputPath, outputPath, mode, chip, isPacketJLUI, new GifConverter.ResultCallback<GifBin>() {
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
