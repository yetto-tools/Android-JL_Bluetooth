package com.jieli.btsmart.tool.room.entity;

import android.os.Parcel;
import android.os.Parcelable;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.jieli.btsmart.tool.room.converter.IntArrayConverter;

/**
 * @ClassName: HearingAidFittingRecordEntity
 * @Description: Assistive-listening fitting record
 * @Author: ZhangHuanMing
 * @CreateDate: 2022/6/27 16:28
 */
@Entity(tableName = "tb_fitting_record")
@TypeConverters({IntArrayConverter.class})
public class HearingAidFittingRecordEntity implements Parcelable {
    public HearingAidFittingRecordEntity() {
    }

    @PrimaryKey(autoGenerate = true)
    public int id;
    public String recordKey;//channelsNum+channelsFreqs  filter by channelsNum and channelsFreqs
    //Record name
    public String recordName;
    //Record time
    public long time;
    //Version
    public int version;
    //Number of channels
    public int channelsNum;
    //Gain type
    public int gainsType;
    //Channel frequency array
    public int[] channelsFreqs;
    //Left-ear channel value array
    public float[] leftChannelsValues;
    //Right-ear channel value array
    public float[] rightChannelsValues;


    protected HearingAidFittingRecordEntity(Parcel in) {
        id = in.readInt();
        recordKey = in.readString();
        recordName = in.readString();
        time = in.readLong();
        channelsNum = in.readInt();
        gainsType = in.readInt();
        channelsFreqs = in.createIntArray();
        leftChannelsValues = in.createFloatArray();
        rightChannelsValues = in.createFloatArray();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeInt(id);
        dest.writeString(recordKey);
        dest.writeString(recordName);
        dest.writeLong(time);
        dest.writeInt(channelsNum);
        dest.writeInt(gainsType);
        dest.writeIntArray(channelsFreqs);
        dest.writeFloatArray(leftChannelsValues);
        dest.writeFloatArray(rightChannelsValues);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<HearingAidFittingRecordEntity> CREATOR = new Creator<HearingAidFittingRecordEntity>() {
        @Override
        public HearingAidFittingRecordEntity createFromParcel(Parcel in) {
            return new HearingAidFittingRecordEntity(in);
        }

        @Override
        public HearingAidFittingRecordEntity[] newArray(int size) {
            return new HearingAidFittingRecordEntity[size];
        }
    };

    public static String createKey(String macString, int channelsNum) {
        return "mac:" + macString + "channelsNum:" + channelsNum;
    }
}
