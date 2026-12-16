package com.jieli.btsmart.ui.widget.visualizer.record.data;

/**
 * IdleState
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Idle state
 * @since 2025/7/9
 */
public class IdleState extends State {
    /**
     * Result code
     */
    private final int code;
    /**
     * Description
     */
    private final String message;

    public IdleState(int code, String message) {
        super(STATE_IDLE);
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return "IdleState{" +
                "code=" + code +
                ", message='" + message + '\'' +
                '}';
    }
}
