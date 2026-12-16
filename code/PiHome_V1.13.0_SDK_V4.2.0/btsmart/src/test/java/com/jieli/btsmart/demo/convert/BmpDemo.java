package com.jieli.btsmart.demo.convert;

import com.jieli.bmp_convert.BmpConvert;
import com.jieli.bmp_convert.ConvertParam;
import com.jieli.bmp_convert.ConvertResult;
import com.jieli.bmp_convert.OnConvertListener;

/**
 * BmpDemo
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc
 * @since 2024/7/5
 */
class BmpDemo {

    /**
     * Bitmap image conversion
     */
    public void convertPhoto() {
        //1. Initialize the image conversion object
        BmpConvert bmpConvert = new BmpConvert();
        String inPath = "input file path"; //image format: png, jpg
        String outPath = "output file path"; //output file format: binary file
        //2. Start image conversion
        //The user must choose the algorithm based on the device's chip and performance
        int flag = BmpConvert.TYPE_701N_RGB;                 //701N image conversion algorithm - RGB
        //        flag = BmpConvert.TYPE_695N_RBG;           //695N image conversion algorithm - RGB
        //Supported from V1.1.0+
        //        flag = BmpConvert.TYPE_701N_ARGB;          //701N image conversion algorithm - ARGB
        //Supported from V1.2.0+
        //        flag = BmpConvert.TYPE_701N_RGB_NO_PACK;   //701N image conversion algorithm - RGB & no packing/encapsulation
        //        flag = BmpConvert.TYPE_701N_ARGB_NO_PACK;  //701N image conversion algorithm - ARGB & no packing/encapsulation
        //Supported from V1.4.0+
        //        flag = BmpConvert.TYPE_707N_RGB;           //707N image conversion algorithm - RGB
        //        flag = BmpConvert.TYPE_707N_ARGB;          //707N image conversion algorithm - ARGB
        //        flag = BmpConvert.TYPE_707N_RGB_NO_PACK;   //707N image conversion algorithm - RGB & no packing/encapsulation
        //        flag = BmpConvert.TYPE_707N_ARGB_NO_PACK;  //707N image conversion algorithm - ARGB & no packing/encapsulation
        //Supported from V1.6.0+
        //        flag = BmpConvert.TYPE_701N_JPEG;          //701N image conversion algorithm - JPEG
        //Supported from V1.6.0+
        //Specify the output encoding format; default: ConvertParam.FORMAT_ARGB_8565
        int format = ConvertParam.FORMAT_AUTO;              //Automatically choose the smallest format after compression: ARGB8565 or ARGB8888
        //        format = ConvertParam.FORMAT_ARGB_8565;   //Specify ARGB8565 output. If the algorithm is RGB, this becomes RGB565 output
        //        format = ConvertParam.FORMAT_ARGB_8888;   //Specify ARGB8888 output. If the algorithm is RGB, this becomes RGB888 output
        //Build the conversion parameters
        ConvertParam param = new ConvertParam().setFormat(format);
        //Run the image transcoding feature
        bmpConvert.bitmapConvert(flag, inPath, outPath, param, new OnConvertListener() {

            @Override
            public void onStart(String path) {
                //Callback: conversion started
                //path: input file path
            }

            @Override
            public void onStop(boolean result, String output) {
                //Callback: conversion ended
                //result: conversion result
                //output: output file path
            }

            @Override
            public void onStop(ConvertResult convertResult, String s) {

            }
        });
        //3. When the image conversion feature is no longer needed, release the image conversion object
        //        bmpConvert.release();
    }
}
