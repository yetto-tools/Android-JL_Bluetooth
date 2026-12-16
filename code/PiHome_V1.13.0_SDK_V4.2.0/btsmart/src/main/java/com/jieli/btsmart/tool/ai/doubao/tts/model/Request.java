package com.jieli.btsmart.tool.ai.doubao.tts.model;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.gson.annotations.SerializedName;
import com.jieli.btsmart.tool.ai.doubao.basic.AIConfig;

/**
 * Request
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Request config
 * @since 2025/6/24
 */
public class Request implements Parcelable {

    /**
     * Non-streaming
     * <p>
     * HTTP can only use query
     * </p>
     */
    public static final String OP_QUERY = "query";
    /**
     * Streaming
     */
    public static final String OP_SUBMIT = "submit";

    /**
     * Request ID
     *
     * <p>Required</p>
     */
    @SerializedName("reqid")
    private final String reqID;
    /**
     * Text to synthesize
     *
     * <p>Required</p>
     */
    private final String text;
    /**
     * Text type
     *
     * <p>Optional</p>
     */
    @SerializedName("text_type")
    private final String textType;
    /**
     * Operation
     *
     * <p>Required</p>
     */
    private final String operation;
    /**
     * Whether to enable trailing silence
     *
     * <p>
     * Optional<br/>
     * The [silenceDuration] field takes effect only when this field is true
     * </p>
     */
    private final Boolean enableTrailingSilenceAudio;
    /**
     * Trailing silence
     *
     * <p>
     * Optional<br/>
     * Value range: [[0, 30000]] ms
     * </p>
     */
    private final Integer silenceDuration;
    /**
     * Extra parameters
     *
     * <p>Optional</p>
     */
    @SerializedName("extra_param")
    private final String extraParam;
    /**
     * Whether to enable markdown parsing and filtering,
     *
     * <p>Optional</p>
     */
    @SerializedName("disable_markdown_filter")
    private final Boolean disableMarkdownFilter;

    public Request(String reqID, String text) {
        this(reqID, text, null, OP_SUBMIT);
    }

    public Request(String reqID, String text, String textType, String operation) {
        this(reqID, text, textType, operation, null, null, null, null);
    }

    public Request(String reqID, String text, String textType, String operation, Boolean enableTrailingSilenceAudio,
                   Integer silenceDuration, String extraParam, Boolean disableMarkdownFilter) {
        this.reqID = reqID;
        this.text = text;
        this.textType = textType;
        this.operation = operation;
        this.enableTrailingSilenceAudio = enableTrailingSilenceAudio;
        this.silenceDuration = silenceDuration;
        this.extraParam = extraParam;
        this.disableMarkdownFilter = disableMarkdownFilter;
    }

    protected Request(Parcel in) {
        reqID = in.readString();
        text = in.readString();
        textType = in.readString();
        operation = in.readString();
        byte tmpEnableTrailingSilenceAudio = in.readByte();
        enableTrailingSilenceAudio = tmpEnableTrailingSilenceAudio == 0 ? null : tmpEnableTrailingSilenceAudio == 1;
        if (in.readByte() == 0) {
            silenceDuration = null;
        } else {
            silenceDuration = in.readInt();
        }
        extraParam = in.readString();
        byte tmpDisableMarkdownFilter = in.readByte();
        disableMarkdownFilter = tmpDisableMarkdownFilter == 0 ? null : tmpDisableMarkdownFilter == 1;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(reqID);
        dest.writeString(text);
        dest.writeString(textType);
        dest.writeString(operation);
        dest.writeByte((byte) (enableTrailingSilenceAudio == null ? 0 : enableTrailingSilenceAudio ? 1 : 2));
        if (silenceDuration == null) {
            dest.writeByte((byte) 0);
        } else {
            dest.writeByte((byte) 1);
            dest.writeInt(silenceDuration);
        }
        dest.writeString(extraParam);
        dest.writeByte((byte) (disableMarkdownFilter == null ? 0 : disableMarkdownFilter ? 1 : 2));
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Creator<Request> CREATOR = new Creator<Request>() {
        @Override
        public Request createFromParcel(Parcel in) {
            return new Request(in);
        }

        @Override
        public Request[] newArray(int size) {
            return new Request[size];
        }
    };

    public String getReqID() {
        return reqID;
    }

    public String getText() {
        return text;
    }

    public String getTextType() {
        return textType;
    }

    public String getOperation() {
        return operation;
    }

    public Boolean getEnableTrailingSilenceAudio() {
        return enableTrailingSilenceAudio;
    }

    public Integer getSilenceDuration() {
        return silenceDuration;
    }

    public String getExtraParam() {
        return extraParam;
    }

    public Boolean getDisableMarkdownFilter() {
        return disableMarkdownFilter;
    }

    @Override
    public String toString() {
        return AIConfig.gson.toJson(this);
    }
}
