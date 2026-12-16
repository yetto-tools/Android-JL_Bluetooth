package com.jieli.btsmart.tool.location;

import android.bluetooth.BluetoothDevice;

import com.amap.api.location.AMapLocation;
import com.amap.api.services.geocoder.GeocodeResult;
import com.amap.api.services.geocoder.RegeocodeResult;

/**
 * Location info listener
 *
 * @author zqjasonZhong
 * @since 2020/7/8
 */
public interface OnLocationInfoListener {

    /**
     * Address/location changed callback
     *
     * @param location location info
     * @param device device whose info is being updated
     */
    void onLocationInfoChange(AMapLocation location, BluetoothDevice device);

    /**
     * Reverse geocoding callback
     */
    void onRegeocodeSearched(RegeocodeResult regeocodeResult, int rCode);

    /**
     * Geocoding query callback
     */
    void onGeocodeSearched(GeocodeResult geocodeResult, int rCode);
}
