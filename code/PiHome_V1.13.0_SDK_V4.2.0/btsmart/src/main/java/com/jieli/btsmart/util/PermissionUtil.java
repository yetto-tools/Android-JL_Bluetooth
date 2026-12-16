package com.jieli.btsmart.util;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Build;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.jieli.btsmart.BuildConfig;

/**
 * Permission utility class
 *
 * @author zqjasonZhong
 * @date 2020/4/8
 */
public class PermissionUtil {
    /**
     * Whether location read permission is granted
     *
     * @param context context
     * @return result
     */
    public static boolean isHasLocationPermission(Context context) {
        return isHasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
                || isHasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION);
    }

    /**
     * Whether storage read/write permission is granted
     *
     * @param context context
     * @return result
     */
    public static boolean isHasStoragePermission(Context context) {
        return isHasPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) || isHasPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE);
    }

    /**
     * Whether Bluetooth operation permission is granted
     *
     * @param context context
     * @return result
     */
    public static boolean hasBluetoothPermission(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return isHasPermission(context, Manifest.permission.BLUETOOTH_SCAN) && isHasPermission(context, Manifest.permission.BLUETOOTH_CONNECT);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            return isHasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) || isHasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION);
        }
        return true;
    }

    /**
     * Whether contacts read/write permission is granted
     *
     * @param context context
     * @return result
     */
   /* public static boolean isContactPermission(Context context) {
        return isHasPermission(context, Manifest.permission.READ_CONTACTS) && isHasPermission(context, Manifest.permission.READ_CALL_LOG);
    }*/

    /**
     * Whether recording permission is granted
     *
     * @param context context
     * @return result
     */
    public static boolean isRecordPermission(Context context) {
        return isHasPermission(context, Manifest.permission.RECORD_AUDIO);
    }

    /**
     * Whether the specified permission is granted
     *
     * @param context    context
     * @param permission permission
     *                   <p>See {@link Manifest.permission}</p>
     * @return result
     */
    public static boolean isHasPermission(Context context, String permission) {
        return context != null && ActivityCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Check whether the GPS location feature is enabled
     *
     * @param context context
     * @return result
     */
    public static boolean checkGpsProviderEnable(Context context) {
        if (context == null) return false;
        LocationManager locManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        return locManager != null && locManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }

    /**
     * Check whether the specified permission can still trigger a prompt dialog
     *
     * @param activity   display screen
     * @param permission specified permission
     * @return result
     */
    public static boolean checkPermissionShouldShowDialog(AppCompatActivity activity, String permission) {
        return permission != null && ActivityCompat.shouldShowRequestPermissionRationale(activity, permission);
    }

    /**
     * Check whether Bluetooth connect permission is granted
     *
     * @param context context
     * @return result
     */
    public static boolean checkHasConnectPermission(Context context) {
        if (null == context) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return isHasPermission(context, Manifest.permission.BLUETOOTH_CONNECT);
        }
        return true;
    }

    /**
     * Check whether Bluetooth scan permission is granted
     *
     * @param context context
     * @return result
     */
    public static boolean checkHasScanPermission(Context context) {
        if (null == context) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return isHasPermission(context, Manifest.permission.BLUETOOTH_SCAN);
        }
        return true;
    }

    /**
     * Check whether permission to read music files is granted
     *
     * @param context context
     * @return result
     */
    public static boolean hasReadMusicPermission(Context context) {
        if (null == context) return false;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return isHasPermission(context, Manifest.permission.READ_MEDIA_AUDIO);
        }
        return isHasPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE);
    }
}
