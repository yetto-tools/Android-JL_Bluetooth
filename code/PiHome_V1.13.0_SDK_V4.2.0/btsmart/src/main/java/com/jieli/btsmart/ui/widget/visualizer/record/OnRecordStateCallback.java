package com.jieli.btsmart.ui.widget.visualizer.record;

import androidx.annotation.NonNull;

import com.jieli.btsmart.ui.widget.visualizer.record.data.State;


/**
 * OnRecordStateCallback
 *
 * @author zqjasonZhong
 * @email zhongzhuocheng@zh-jieli.com
 * @desc Recording state callback
 * @since 2025/7/9
 */
public interface OnRecordStateCallback {

    /**
     * State change callback
     *
     * @param state RecordState recording state
     */
    void onChange(@NonNull State state);
}
