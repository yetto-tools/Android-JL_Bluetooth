package com.jieli.btsmart.data.model.bluetooth;

import androidx.annotation.NonNull;

/**
 *File formats supported by the device
 */
public class FileFormatInfo {
    private String format;  //File formats supported by the device

    public FileFormatInfo(String format) {
        setFormat(format);
    }

    public String getFormat() {
        return format;
    }

    public void setFormat(String format) {
        this.format = format;
    }

    @NonNull
    @Override
    public String toString() {
        return "FileFormatInfo{" +
                "format='" + format + '\'' +
                '}';
    }
}
