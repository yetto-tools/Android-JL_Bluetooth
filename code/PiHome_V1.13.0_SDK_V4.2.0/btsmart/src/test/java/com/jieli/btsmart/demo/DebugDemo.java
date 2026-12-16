package com.jieli.btsmart.demo;

import android.content.Context;

import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.BuildConfig;

import org.junit.Test;

/**
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Debug test
 * @since 2022/4/13
 */
public class DebugDemo {

    public void configDebug(Context context) {
        //log configuration
        //context    --- context; getApplicationContext() is recommended
        //log        --- whether to print output; recommended on during development and off for release
        //isSaveFile --- whether to save log files; recommended on during development and off for release
        JL_Log.configureLog(context, BuildConfig.DEBUG, BuildConfig.DEBUG);
    }

    @Test
    public void multiLibsDebug() {
        com.jieli.jl_bt_ota.util.JL_Log.setLog(JL_Log.isLog());
        if(JL_Log.isLog()){
            com.jieli.jl_bt_ota.util.JL_Log.setLogOutput(new com.jieli.jl_bt_ota.util.JL_Log.ILogOutput() {
                @Override
                public void output(String logcat) {
                    JL_Log.i("ota", logcat);
                }
            });
        }
    }
}
