package com.jieli.btsmart.data.model.chargingcase;

import android.os.Parcel;
import android.os.Parcelable;

import com.jieli.bluetooth.bean.charging_case.ChargingCaseInfo;

/**
 * ResourceMsg
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Resource info
 * @since 2025/2/5
 */
public class ResourceMsg implements Parcelable {
    /**
     * Device address
     */
    private final String mac;
    /**
     * Chip model
     */
    private int chip;
    /**
     * Screen length
     */
    private int screenWidth;
    /**
     * Screen width
     */
    private int screenHeight;
    /**
     * Data type
     */
    @ChargingCaseInfo.ResourceType
    private int resourceType;
    /**
     * Original file path
     */
    private String srcFilePath;
    /**
     * Binary file path
     */
    private String binFilePath;
    /**
     * Binary file CRC
     */
    private short binFileCrc;

    public ResourceMsg(String mac) {
        this.mac = mac;
        resourceType = ChargingCaseInfo.TYPE_SCREEN_SAVER;
    }


    protected ResourceMsg(Parcel in) {
        mac = in.readString();
        chip = in.readInt();
        screenWidth = in.readInt();
        screenHeight = in.readInt();
        resourceType = in.readInt();
        srcFilePath = in.readString();
        binFilePath = in.readString();
        binFileCrc = (short) in.readInt();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(mac);
        dest.writeInt(chip);
        dest.writeInt(screenWidth);
        dest.writeInt(screenHeight);
        dest.writeInt(resourceType);
        dest.writeString(srcFilePath);
        dest.writeString(binFilePath);
        dest.writeInt(binFileCrc);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<ResourceMsg> CREATOR = new Creator<ResourceMsg>() {
        @Override
        public ResourceMsg createFromParcel(Parcel in) {
            return new ResourceMsg(in);
        }

        @Override
        public ResourceMsg[] newArray(int size) {
            return new ResourceMsg[size];
        }
    };

    public String getMac() {
        return mac;
    }

    public int getChip() {
        return chip;
    }

    public ResourceMsg setChip(int chip) {
        this.chip = chip;
        return this;
    }

    public int getScreenWidth() {
        return screenWidth;
    }

    public ResourceMsg setScreenWidth(int screenWidth) {
        this.screenWidth = screenWidth;
        return this;
    }

    public int getScreenHeight() {
        return screenHeight;
    }

    public ResourceMsg setScreenHeight(int screenHeight) {
        this.screenHeight = screenHeight;
        return this;
    }

    @ChargingCaseInfo.ResourceType
    public int getResourceType() {
        return resourceType;
    }

    public ResourceMsg setResourceType(@ChargingCaseInfo.ResourceType int resourceType) {
        this.resourceType = resourceType;
        return this;
    }

    public String getSrcFilePath() {
        return srcFilePath;
    }

    public ResourceMsg setSrcFilePath(String srcFilePath) {
        this.srcFilePath = srcFilePath;
        return this;
    }

    public String getBinFilePath() {
        return binFilePath;
    }

    public ResourceMsg setBinFilePath(String binFilePath) {
        this.binFilePath = binFilePath;
        return this;
    }

    public short getBinFileCrc() {
        return binFileCrc;
    }

    public ResourceMsg setBinFileCrc(short binFileCrc) {
        this.binFileCrc = binFileCrc;
        return this;
    }

    @Override
    public String toString() {
        return "ResourceMsg{" +
                "mac='" + mac + '\'' +
                ", chip='" + chip + '\'' +
                ", screenWidth=" + screenWidth +
                ", screenHeight=" + screenHeight +
                ", resourceType=" + resourceType +
                ", srcFilePath='" + srcFilePath + '\'' +
                ", binFilePath='" + binFilePath + '\'' +
                ", binFileCrc=" + binFileCrc +
                '}';
    }
}
