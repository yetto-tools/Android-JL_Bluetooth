package com.jieli.btsmart.util;

import android.app.Service;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;

import com.jieli.btsmart.R;

/**
 * @ClassName: ShakeItUtil
 * @Description: Shake feature
 * @Author: ZhangHuanMing
 * @CreateDate: 2021/1/29 9:50
 */
public class ShakeItUtil {
    private final Context mContext;
    private final SensorManager sensorManager;
    private final ShakeSensorListener shakeListener;
    private final Handler mUIHandler = new Handler(Looper.getMainLooper());

    private ShakeItListener mShakeItListener;
    boolean isStart = false;

    public ShakeItUtil(Context context) {
        this.mContext = context;
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        shakeListener = new ShakeSensorListener();
        //Register to listen to the accelerometer
    }

    public void startShakeIt() {
        if (isStart) return;
        isStart = true;
        sensorManager.registerListener(shakeListener, sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER),
                SensorManager.SENSOR_DELAY_UI);
    }

    public void stopShakeIt() {
        //Unregister
        if (!isStart) return;
        isStart = false;
        sensorManager.unregisterListener(shakeListener);
    }

    public void setShakeItListener(ShakeItListener shakeItListener) {
        this.mShakeItListener = shakeItListener;
    }

    public void release() {
        stopShakeIt();
        mUIHandler.removeCallbacksAndMessages(null);
    }

    private class ShakeSensorListener implements SensorEventListener {
        boolean isShake = false;

        @Override
        public void onSensorChanged(SensorEvent event) {
            if (isShake) return;
            int type = event.sensor.getType();
            if (type == Sensor.TYPE_ACCELEROMETER) {
                float[] values = event.values;
                /*
                 * x: gravitational acceleration along the x axis, positive to the right; the screen's width direction is the x axis
                 * y: gravitational acceleration along the y axis, positive forward; the screen's height direction is the y axis
                 * z: gravitational acceleration along the z axis, positive upward; perpendicular to the screen is the z axis
                 */
                float x = Math.abs(values[0]);
                float y = Math.abs(values[1]);
                float z = Math.abs(values[2]);
                //Acceleration above 19 counts as a successful shake
                if (x > 35 || y > 30 || z > 45) {
                    Log.d("TAG", "onSensorChanged: x : " + x + " y : " + y + " z : " + z);
                    isShake = true;
                    if (mShakeItListener != null) {
                        mShakeItListener.onShakeItStart();
                    }
                    //Play sound
//                    playSound(mContext);//When FM receives audio input, the device switches mode automatically
                    //Vibrate; mind the permission
                    vibrate(500);
                    //Simulated network-delay operation; this could request the server here...
                    mUIHandler.postDelayed(() -> {
                        if (mShakeItListener != null) {
                            mShakeItListener.onShakeItEnd();
                        }
                        isShake = false;
                    }, 1000);
                }
            }
        }

        @Override
        public void onAccuracyChanged(Sensor sensor, int i) {

        }
    }

    private void playSound(Context context) {
        MediaPlayer player = MediaPlayer.create(context, R.raw.shake_sound);
        player.start();
    }

    private void vibrate(long milliseconds) {
        if (null == mContext || Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        Vibrator vibrator = (Vibrator) mContext.getSystemService(Service.VIBRATOR_SERVICE);
        if (vibrator != null && vibrator.hasVibrator()) {// Check whether the phone has a vibrator
            VibrationEffect vibrationEffect = VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE);
            vibrator.vibrate(vibrationEffect);
        }
    }

    public interface ShakeItListener {
        void onShakeItStart();

        void onShakeItEnd();
    }
}
