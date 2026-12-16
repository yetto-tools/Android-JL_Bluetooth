package com.jieli.btsmart.ui.widget.wheelview.listener;

import android.view.MotionEvent;

import com.jieli.btsmart.ui.widget.wheelview.view.WheelView;


/**
 * Gesture listener
 */
public final class LoopViewGestureListener extends android.view.GestureDetector.SimpleOnGestureListener {

    private final WheelView wheelView;


    public LoopViewGestureListener(WheelView wheelView) {
        this.wheelView = wheelView;
    }

    @Override
    public final boolean onFling(MotionEvent e1, MotionEvent e2, float velocityX, float velocityY) {
        wheelView.scrollBy(velocityY);
        return true;
    }
}
