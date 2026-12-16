package com.jieli.btsmart.demo;

import com.jieli.bmp_convert.BmpConvert;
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
     *
     * @param inPath  input file path<p>e.g. in.png, in.jpg</p>
     * @param outPath output file path<p>e.g. out.res, out</p>
     */
    public void convertPhoto(String inPath, String outPath) {
        //1. Initialize the image conversion object
        BmpConvert bmpConvert = new BmpConvert();
        //Determine the algorithm type
        int flag = BmpConvert.TYPE_BR_28; //JL701N-WATCH-SDK image conversion algorithm - RGB
        //flag = BmpConvert.TYPE_BR_23;   //AC695N-WATCH-SDK image conversion algorithm - RGB
        //flag = BmpConvert.TYPE_BR_28_ALPHA; //JL701N-WATCH-SDK image conversion algorithm - ARGB
        //flag = BmpConvert.TYPE_BR_28_RAW;   //JL701N-WATCH-SDK image conversion algorithm - RGB & no packing/encapsulation
        //flag = BmpConvert.TYPE_BR_28_ALPHA_RAW;  //JL701N-WATCH-SDK image conversion algorithm - ARGB & no packing/encapsulation
        //2. Start image conversion
        bmpConvert.bitmapConvert(flag, inPath, outPath, new OnConvertListener() {
            //Callback: conversion started
            //path: input file path
            @Override
            public void onStart(String path) {

            }

            //Callback: conversion ended
            //result: conversion result
            //output: output file path
            @Override
            public void onStop(boolean result, String output) {

            }

            @Override
            public void onStop(ConvertResult convertResult, String s) {

            }
        });
        //3. When the image conversion feature is no longer needed, release the image conversion object
        //bmpConvert.release();
    }
}
