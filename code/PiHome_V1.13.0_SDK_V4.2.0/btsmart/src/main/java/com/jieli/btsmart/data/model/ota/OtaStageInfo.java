package com.jieli.btsmart.data.model.ota;

import androidx.annotation.NonNull;

/**
 * OTA stage info
 *
 * @author zqjasonZhong
 * @since 2020/5/19
 */
@SuppressWarnings("UnusedReturnValue")
public class OtaStageInfo {
    //Stage
    private int stage;
    //Progress
    private int progress;
    //Info
    private String message;

    //Idle - no update stage
    public final static int STAGE_IDLE = 0;
    //Idle - update available stage
    public final static int STAGE_IDLE_DOWNLOAD = 1;
    //Preparation stage
    public final static int STAGE_PREPARE = 2;
    //Upgrade-ready stage
    public final static int STAGE_UPGRADE = 3;
    //Upgrading stage
    public final static int STAGE_UPGRADING = 4;

    public OtaStageInfo(int stage){
        this(stage, 0);
    }

    public OtaStageInfo(int stage, int progress){
        this(stage, progress, null);
    }

    public OtaStageInfo(int stage, int progress, String message){
        setStage(stage);
        setProgress(progress);
        setMessage(message);
    }

    public int getStage() {
        return stage;
    }

    public OtaStageInfo setStage(int stage) {
        this.stage = stage;
        return this;
    }

    public int getProgress() {
        return progress;
    }

    public OtaStageInfo setProgress(int progress) {
        this.progress = progress;
        return this;
    }

    public String getMessage() {
        return message;
    }

    public OtaStageInfo setMessage(String message) {
        this.message = message;
        return this;
    }

    @NonNull
    @Override
    public String toString() {
        return "OtaStageInfo{" +
                "stage=" + stage +
                ", progress=" + progress +
                ", message='" + message + '\'' +
                '}';
    }
}
