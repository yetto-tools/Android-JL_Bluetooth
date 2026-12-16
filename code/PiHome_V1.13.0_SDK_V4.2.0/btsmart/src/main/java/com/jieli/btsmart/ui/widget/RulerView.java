package com.jieli.btsmart.ui.widget;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.Log;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.Nullable;

import com.jieli.bluetooth.utils.JL_Log;
import com.jieli.btsmart.R;
import com.jieli.component.utils.ValueUtil;

import java.lang.ref.WeakReference;
import java.math.BigDecimal;

/**
 * Created by lsp on 2017/10/13 10 47
 * Email:6161391073@qq.com
 */

public class RulerView extends View {
    private static final String TAG = "RulerView";
    /**
     * Spacing between two major ticks; default is 1
     */
    private int scaleLimit = 1;
    /**
     * Ruler height
     */
    private int rulerHeight = 50;

    /**
     * Height between the ruler and the top of the screen and the result
     */
    private int rulerToResultgap = rulerHeight / 4;
    /**
     * Number of equal parts the scale is divided into
     */
    private int scaleCount = 10;  //Number of parts the scale is divided into
    /**
     * Tick spacing
     */
    private int scaleGap = 20;
    /**
     * Minimum tick value
     */
    private int minScale = 0;
    /**
     * Tick shown first
     */
    private float firstScale = 50f;
    /**
     * Maximum tick value
     */
    private float maxScale = 100;
    /**
     * Maximum tick value
     */
    private float maxScaleValue = 100;
    /**
     * Background color
     */
    private int bgColor = 0xfffcfffc;
    /**
     * Minor tick color
     */
    private int smallScaleColor = 0xff999999;
    /**
     * Medium tick color
     */
    private int midScaleColor = 0xff666666;
    /**
     * Major tick color
     */
    private int largeScaleColor = 0xff50b586;
    /**
     * Tick color
     */
    private int scaleNumColor = 0xff333333;
    /**
     * Result value color
     */
    private int resultNumColor = 0xff50b586;
    /**
     * kg unit color
     */
    private String unit = "kg";
    /**
     * kg unit color
     */
    private int unitColor = 0xff50b586;
    /**
     * Minor tick thickness
     */
    private int smallScaleStroke = 1;
    /**
     * Medium tick thickness
     */
    private int midScaleStroke = 2;
    /**
     * Major tick thickness
     */
    private int largeScaleStroke = 3;
    /**
     * Result font size
     */
    private int resultNumTextSize = 20;
    /**
     * Tick font size
     */
    private int scaleNumTextSize = 16;
    /**
     * Unit font size
     */
    private int unitTextSize = 13;
    /**
     * Whether to show the tick result
     */
    private boolean showScaleResult = true;
    /**
     * Whether the background shows rounded corners
     */
    private boolean isBgRoundRect = true;

    /**
     * Result callback
     */
    private OnChooseResulterListener onChooseResulterListener;
    /**
     * Select a tick by sliding
     */
    private float computeScale = -1;
    /**
     * Current tick
     */
    public float currentScale = firstScale;

    private ValueAnimator valueAnimator;
    private final VelocityTracker velocityTracker = VelocityTracker.obtain();
    private String resultText = String.valueOf(firstScale);
    private Paint bgPaint;
    private Paint smallScalePaint;
    private Paint midScalePaint;
    private Paint lagScalePaint;
    private Paint scaleNumPaint;
    private Paint resultNumPaint;
    private Paint kgPaint;
    private Rect scaleNumRect;
    private Rect resultNumRect;
    private Rect kgRect;
    private RectF bgRect;
    private int height, width;
    private int smallScaleHeight;
    private int midScaleHeight;
    private int lagScaleHeight;
    private int rulerRight = 0;
    private int resultNumRight;
    private float downX;
    private float moveX = 0;
    private float currentX;
    private float lastMoveX = 0;
    private boolean isUp = false;
    private int leftScroll;
    private int rightScroll;
    private int xVelocity;

    private int drawStartY;

    private int readMaxScale;

    public RulerView(Context context) {
        this(context, null);
    }

    public RulerView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public RulerView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        setAttr(attrs, defStyleAttr);
        init();
    }

    public void setOnChooseResulterListener(OnChooseResulterListener onChooseResulterListener) {
        this.onChooseResulterListener = onChooseResulterListener;
    }

    private void setAttr(AttributeSet attrs, int defStyleAttr) {

        TypedArray a = getContext().getTheme().obtainStyledAttributes(attrs, R.styleable.RulerView, defStyleAttr, 0);

        scaleLimit = a.getInt(R.styleable.RulerView_scaleLimit, scaleLimit);

        rulerHeight = a.getDimensionPixelSize(R.styleable.RulerView_rulerHeight, (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, rulerHeight, getResources().getDisplayMetrics()));

        rulerToResultgap = a.getDimensionPixelSize(R.styleable.RulerView_rulerToResultgap, (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, rulerToResultgap, getResources().getDisplayMetrics()));

        scaleCount = a.getInt(R.styleable.RulerView_scaleCount, scaleCount);

        scaleGap = a.getDimensionPixelSize(R.styleable.RulerView_scaleGap, (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, scaleGap, getResources().getDisplayMetrics()));
        scaleGap = ValueUtil.dp2px(getContext(), scaleGap);

        minScale = a.getInt(R.styleable.RulerView_minScale, minScale) / scaleLimit;

        firstScale = a.getFloat(R.styleable.RulerView_firstScale, firstScale) / scaleLimit;

        maxScale = a.getFloat(R.styleable.RulerView_maxScale, maxScale) / scaleLimit;

        bgColor = a.getColor(R.styleable.RulerView_rulerBgColor, bgColor);

        smallScaleColor = a.getColor(R.styleable.RulerView_rulerSmallScaleColor, smallScaleColor);

        midScaleColor = a.getColor(R.styleable.RulerView_midScaleColor, midScaleColor);

        largeScaleColor = a.getColor(R.styleable.RulerView_largeScaleColor, largeScaleColor);

        scaleNumColor = a.getColor(R.styleable.RulerView_scaleNumColor, scaleNumColor);

        resultNumColor = a.getColor(R.styleable.RulerView_resultNumColor, resultNumColor);

        unitColor = a.getColor(R.styleable.RulerView_unitColor, unitColor);

        String tempUnit = unit;
        unit = a.getString(R.styleable.RulerView_unit);
        if (TextUtils.isEmpty(unit)) {
            unit = tempUnit;
        }

        smallScaleStroke = a.getDimensionPixelSize(R.styleable.RulerView_smallScaleStroke, (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, smallScaleStroke, getResources().getDisplayMetrics()));

        midScaleStroke = a.getDimensionPixelSize(R.styleable.RulerView_midScaleStroke, (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, midScaleStroke, getResources().getDisplayMetrics()));
        largeScaleStroke = a.getDimensionPixelSize(R.styleable.RulerView_largeScaleStroke, (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, largeScaleStroke, getResources().getDisplayMetrics()));
        resultNumTextSize = a.getDimensionPixelSize(R.styleable.RulerView_resultNumTextSize, (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, resultNumTextSize, getResources().getDisplayMetrics()));

        scaleNumTextSize = a.getDimensionPixelSize(R.styleable.RulerView_scaleNumTextSize, (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, scaleNumTextSize, getResources().getDisplayMetrics()));

        unitTextSize = a.getDimensionPixelSize(R.styleable.RulerView_unitTextSize, (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, unitTextSize, getResources().getDisplayMetrics()));


        showScaleResult = a.getBoolean(R.styleable.RulerView_showScaleResult, showScaleResult);
        isBgRoundRect = a.getBoolean(R.styleable.RulerView_isBgRoundRect, isBgRoundRect);

        a.recycle();
    }


    private void init() {
        bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        smallScalePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        midScalePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        lagScalePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        scaleNumPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        resultNumPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        kgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        bgPaint.setColor(bgColor);
        smallScalePaint.setColor(smallScaleColor);
        midScalePaint.setColor(midScaleColor);
        lagScalePaint.setColor(largeScaleColor);
        scaleNumPaint.setColor(scaleNumColor);
        resultNumPaint.setColor(resultNumColor);
        kgPaint.setColor(unitColor);

        resultNumPaint.setStyle(Paint.Style.FILL);
        kgPaint.setStyle(Paint.Style.FILL);
        bgPaint.setStyle(Paint.Style.FILL);
        smallScalePaint.setStyle(Paint.Style.FILL);
        midScalePaint.setStyle(Paint.Style.FILL);
        lagScalePaint.setStyle(Paint.Style.FILL);

        lagScalePaint.setStrokeCap(Paint.Cap.ROUND);
        midScalePaint.setStrokeCap(Paint.Cap.ROUND);
        smallScalePaint.setStrokeCap(Paint.Cap.ROUND);

        smallScalePaint.setStrokeWidth(smallScaleStroke);
        midScalePaint.setStrokeWidth(midScaleStroke);
        lagScalePaint.setStrokeWidth(largeScaleStroke);

        resultNumPaint.setTextSize(resultNumTextSize);
        kgPaint.setTextSize(unitTextSize);
        scaleNumPaint.setTextSize(scaleNumTextSize);

        bgRect = new RectF();
        resultNumRect = new Rect();
        scaleNumRect = new Rect();
        kgRect = new Rect();

        resultNumPaint.getTextBounds(resultText, 0, resultText.length(), resultNumRect);
        kgPaint.getTextBounds(resultText, 0, 1, kgRect);

        smallScaleHeight = rulerHeight / 4;
        midScaleHeight = rulerHeight / 2;
        lagScaleHeight = rulerHeight; //rulerHeight / 2 + 5;
        drawStartY = rulerHeight / 2;
        valueAnimator = new ValueAnimator();

    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec);
        int heightModule = MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);
        int widthSize = MeasureSpec.getSize(widthMeasureSpec);

        switch (heightModule) {
            case MeasureSpec.AT_MOST:
            case MeasureSpec.UNSPECIFIED:
                height = rulerHeight + (showScaleResult ? resultNumRect.height() : 0) + rulerToResultgap * 2 + getPaddingTop() + getPaddingBottom() + ValueUtil.dp2px(getContext(), 20);
                break;
            case MeasureSpec.EXACTLY:
                height = heightSize + getPaddingTop() + getPaddingBottom();
                break;
        }

        width = widthSize + getPaddingLeft() + getPaddingRight();

        setMeasuredDimension(width, height);

    }

    @Override
    protected void onDraw(Canvas canvas) {
        drawBg(canvas);
        drawScaleAndNum(canvas);
        drawResultText(canvas, resultText);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        currentX = event.getX();
        isUp = false;
        velocityTracker.computeCurrentVelocity(500);
        velocityTracker.addMovement(event);
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                //On touch-down, if the property animation has not finished, stop it and record the current touch position
                if (valueAnimator != null && valueAnimator.isRunning()) {
                    valueAnimator.end();
                    valueAnimator.cancel();
                }
                downX = event.getX();
                break;
            case MotionEvent.ACTION_MOVE:
                //While sliding, use the hypothetical slide distance to limit movement beyond the left and right boundaries.
                moveX = currentX - downX + lastMoveX;
                if (moveX >= width / 2) {
                    moveX = width / 2;
                } else if (moveX <= getWhichScalMovex(maxScale)) {
                    moveX = getWhichScalMovex(maxScale);
                    JL_Log.d(TAG, "moveX = " + moveX + ", max = " + getWhichScalMovex(maxScale));
                }
                break;
            case MotionEvent.ACTION_UP:
                //Create an inertial slide when the finger lifts
                lastMoveX = moveX;
                xVelocity = (int) velocityTracker.getXVelocity();
                autoVelocityScroll(xVelocity);
                velocityTracker.clear();
                break;
        }
        invalidate();
        return true;
    }

    private void autoVelocityScroll(int xVelocity) {
        //The inertial slide code: speed, distance and duration must be tuned well; there are probably algorithms online for this. This inertial slide was tuned through many test runs.
        if (Math.abs(xVelocity) < 50) {
            isUp = true;
            return;
        }
        if (valueAnimator.isRunning()) {
            return;
        }
        valueAnimator = ValueAnimator.ofInt(0, xVelocity / 20).setDuration(Math.abs(xVelocity / 10));
        valueAnimator.setInterpolator(new DecelerateInterpolator());
        valueAnimator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(ValueAnimator animation) {
                moveX += (int) animation.getAnimatedValue();
                if (moveX >= width / 2) {
                    moveX = width / 2;
                } else if (moveX <= getWhichScalMovex(maxScale)) {
                    moveX = getWhichScalMovex(maxScale);
                }
                lastMoveX = moveX;
                invalidate();
            }

        });
        valueAnimator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                isUp = true;
                invalidate();
            }
        });

        valueAnimator.start();
    }

    private float getWhichScalMovex(float scale) {
        return width / 2 - scaleGap * scaleCount * (scale - minScale);
    }

    private boolean isCallbackScale;

    private void drawScaleAndNum(Canvas canvas) {
        canvas.translate(0, (showScaleResult ? resultNumRect.height() : 0) + rulerToResultgap);//Move the canvas below the result value

        int num1;//Determine the tick position
        float num2;

        if (firstScale != -1) {   //On first entry, compute the hypothetical slide distance moveX that corresponds to the default tick
            moveX = getWhichScalMovex(firstScale);          //If a default slide position is set, compute the distance to slide
            lastMoveX = moveX;
            firstScale = -1;                                //Set the result to -1 so the initial position is not computed again next time
        }

        if (computeScale != -1) {//Elastically slide to the target tick
            Log.d(TAG, "moveX 000 >> " + moveX + ", computeScale >> " + computeScale);
            lastMoveX = moveX;
//            Log.w(TAG, "moveX 111 currentScale >> " + getWhichScalMovex(currentScale)/ scaleLimit + ", computeScale >> " + getWhichScalMovex(computeScale)/ scaleLimit);
            if (valueAnimator != null && !valueAnimator.isRunning()) {
                valueAnimator = ValueAnimator.ofFloat(lastMoveX, getWhichScalMovex(computeScale));
                valueAnimator.addUpdateListener(animation -> {
                    moveX = (float) animation.getAnimatedValue();
//                    Log.d(TAG, "moveX 222 >> " + moveX);
                    lastMoveX = moveX;
                    invalidate();
                });
                valueAnimator.addListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        //This is the result value passed back to the user when sliding ends
                        if (currentScale == computeScale) {
                            if (onChooseResulterListener != null) {
                                onChooseResulterListener.onEndResult(resultText);
                            }
                        } else {
                            moveX = getWhichScalMovex(computeScale);
                            lastMoveX = moveX;
                            isCallbackScale = true;
                        }
                        computeScale = -1;
                    }
                });
                valueAnimator.setDuration(Math.abs((long) ((getWhichScalMovex(computeScale) - lastMoveX))));
                valueAnimator.start();
            }
        }

        num1 = -(int) (moveX / scaleGap);                   //Integer part of the slide tick
        num2 = (moveX % scaleGap);                         //Decimal part of the slide tick

        canvas.save();                                      //Save the current canvas

        rulerRight = 0;                                    //Start drawing the current screen, from the far left

        if (isUp) {   //This code mainly calculates where the tick should stop when the finger lifts and the inertial slide ends
            num2 = ((moveX - width / 2 % scaleGap) % scaleGap);     //Compute the fractional distance from the slide position to the nearest whole tick
            if (num2 <= 0) {
                num2 = scaleGap - Math.abs(num2);
            }
            leftScroll = (int) Math.abs(num2);                        //Distance from the current slide position to the whole tick on the left
            rightScroll = (int) (scaleGap - Math.abs(num2));         //Distance from the current slide position to the whole tick on the right

            float moveX2 = num2 <= scaleGap / 2 ? moveX - leftScroll : moveX + rightScroll; //Finally compute the distance to slide from the current position to a whole tick

            if (valueAnimator != null && !valueAnimator.isRunning()) {      //Finger lifted and no inertial slide is in progress: create an inertial slide
                valueAnimator = ValueAnimator.ofFloat(moveX, moveX2);
                valueAnimator.addUpdateListener(animation -> {
                    moveX = (float) animation.getAnimatedValue();            //Keep sliding to update the new position
                    lastMoveX = moveX;
                    invalidate();
                });
                valueAnimator.addListener(new AnimatorListenerAdapter() {       //Add a listener that returns the final tick value to the user after sliding ends
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        super.onAnimationEnd(animation);
                        //This is the result value passed back to the user when sliding ends
                        if (onChooseResulterListener != null) {
                            onChooseResulterListener.onEndResult(resultText);
                        }
                    }
                });
                valueAnimator.setDuration(300);
                valueAnimator.start();
                isUp = false;
            }

            num1 = (int) -(moveX / scaleGap);                //Recompute the integer and decimal positions of the current slide position
            num2 = (moveX % scaleGap);
        }


        canvas.translate(num2, 0);    //Without this offset, ticks while sliding only land on integers and never between 0 and 1. This could simply be a mode setting, since the original intent is that the pointer should not land on decimals

        //This is the result value continuously passed back to the user while sliding
        currentScale = new WeakReference<>(new BigDecimal(((width / 2 - moveX) / (scaleGap * scaleCount) + minScale) * scaleLimit)).get().setScale(1, BigDecimal.ROUND_HALF_UP).floatValue();
        resultText = String.valueOf(currentScale);


        if (onChooseResulterListener != null) {
            onChooseResulterListener.onScrollResult(resultText); //The interface continuously calls back the result value to the user
        }
        if (isCallbackScale) {
            isCallbackScale = false;
            if (onChooseResulterListener != null) {
                onChooseResulterListener.onEndResult(resultText);
            }
        }
        float startX = 0;
        float stopX = width;
        //Recompute the actual maximum number of ticks
        int maxRealScale = maxScale > Math.round(maxScale) ? Math.round(maxScale) + 1 : Math.round(maxScale);
        //Draw the ticks visible on the current screen; no need to clip the screen. The while loop only runs screen width / tick width times, but most drawing is done with if (curDis < width), so memory use is relatively high.
        while (rulerRight < width) {
            if (num1 % scaleCount == 0) {    //Draw whole-number ticks and labels
                if ((moveX >= 0 && rulerRight < moveX - scaleGap) || width / 2 - rulerRight <= getWhichScalMovex(maxRealScale + 1) - moveX) {
                    //If the slide goes out of range, do not draw; remove the left and right boundaries
                } else {
                    float val = (num1 / (float) scaleCount + minScale) * scaleLimit;
//                    JL_Log.e(TAG, " val : " + val + ", max = " + maxScale * scaleLimit);
                    if (val <= maxScale * scaleLimit) {
                        //Draw ticks and tick numbers
                        canvas.drawLine(0, drawStartY, 0, drawStartY + midScaleHeight, midScalePaint);
                        scaleNumPaint.getTextBounds(num1 / scaleGap + minScale + "", 0, (num1 / scaleGap + minScale + "").length(), scaleNumRect);
                        canvas.drawText((int)val + "", -scaleNumRect.width() / 2, lagScaleHeight +
                                (rulerHeight - lagScaleHeight) / 2 + scaleNumRect.height() + ValueUtil.dp2px(getContext(), 10), scaleNumPaint);
                    }

                    if (val == minScale * scaleLimit) {
                        startX = (width >> 1) - ((currentScale - val) * scaleGap / scaleLimit * scaleCount);
                    } else if (val == maxRealScale * scaleLimit) {
                        stopX = (val - currentScale) * scaleGap / scaleLimit * scaleCount + width / 2;
                    }
                }
            } else {   //Draw decimal ticks
                if ((moveX >= 0 && rulerRight < moveX) || width / 2 - rulerRight < getWhichScalMovex(maxRealScale) - moveX) {
                    //If the slide goes out of range, do not draw; remove the left and right boundaries
                } else {
                    float val = (num1 / (float) scaleCount + minScale) * scaleLimit;
//                    JL_Log.w(TAG, " val : " + val + ", max = " + maxScale);
                    if(val <= maxScale * scaleLimit) {
                        //Draw decimal ticks
                        canvas.drawLine(0, drawStartY, 0, drawStartY + smallScaleHeight, smallScalePaint);
                    }
                }
            }
            ++num1;  //Increment tick by 1
            rulerRight += scaleGap;  //The drawn screen distance increases by one tick spacing
            canvas.translate(scaleGap, 0); //Move the canvas to the next tick
        }

        canvas.restore();

        /*if (currentScale == minScale * scaleLimit) {
            startX = width / 2;
        } else if (currentScale == maxScale * scaleLimit) {
            stopX = width / 2;
        }*/
        //Draw the largest tick in the middle of the screen used to select a tick
        canvas.drawLine(width / 2, 0, width / 2, rulerHeight, lagScalePaint);
        canvas.drawLine(startX, drawStartY, stopX, drawStartY, smallScalePaint);
    }

    //Draw the result above: result value + unit
    private void drawResultText(Canvas canvas, String resultText) {
        if (!showScaleResult) {   //Check whether the user has set the current tick value to be shown; if not, skip drawing
            return;
        }
        canvas.translate(0, -resultNumRect.height() - rulerToResultgap / 2);  //Move the canvas to the correct position to draw the result value
        resultNumPaint.getTextBounds(resultText, 0, resultText.length(), resultNumRect);
        canvas.drawText(resultText, width / 2 - resultNumRect.width() / 2, resultNumRect.height(), //Draw the current tick result value
                resultNumPaint);
        resultNumRight = width / 2 + resultNumRect.width() / 2 + 10;
        canvas.drawText(unit, resultNumRight, kgRect.height() + 2, kgPaint);            //Draw the unit 10 px to the right of the current tick result value
    }

    private void drawBg(Canvas canvas) {
        bgRect.set(0, 0, width, height);
        if (isBgRoundRect) {
            canvas.drawRoundRect(bgRect, 20, 20, bgPaint); //20 -> ellipse used for the rounded corner x-radius
        } else {
            canvas.drawRect(bgRect, bgPaint);
        }
    }

    public void computeScrollTo(float scale) {
        scale = scale / scaleLimit;
        if (scale < minScale || scale > maxScale) {
            return;
        }

        computeScale = scale;
        invalidate();

    }

    public interface OnChooseResulterListener {
        void onEndResult(String result);

        void onScrollResult(String result);
    }

    public int getMinScale() {
        return minScale * scaleLimit;
    }

    public float getMaxScale() {
        return maxScale * scaleLimit;
    }

    public float getMaxScaleValue() {
        return maxScaleValue;
    }

    public void setMaxScaleValue(float maxScaleValue) {
        this.maxScaleValue = maxScaleValue;
    }

    public void setRulerHeight(int rulerHeight) {
        this.rulerHeight = rulerHeight;
        invalidate();
    }

    public void setRulerToResultgap(int rulerToResultgap) {
        this.rulerToResultgap = rulerToResultgap;
        invalidate();
    }

    public void setScaleCount(int scaleCount) {
        this.scaleCount = scaleCount;
        invalidate();
    }

    public void setScaleGap(int scaleGap) {
        this.scaleGap = scaleGap;
        invalidate();
    }

    public void setMinScale(int minScale) {
        this.minScale = minScale / scaleLimit;
        invalidate();
    }

    public void setFirstScale(float firstScale) {
        this.firstScale = firstScale / scaleLimit;
        invalidate();
    }

    public void setMaxScale(float maxScale) {
        this.maxScale = maxScale / (float) scaleLimit;
        this.maxScaleValue  = maxScale;
        invalidate();
    }

    public void setScale(int minScale, float maxScale, float firstScale){
        this.minScale = minScale / scaleLimit;
        this.maxScale = maxScale / (float) scaleLimit;
        this.firstScale = firstScale / scaleLimit;
        this.maxScaleValue  = maxScale;
        invalidate();
    }

    public void setBgColor(int bgColor) {
        this.bgColor = bgColor;
        invalidate();
    }

    public void setSmallScaleColor(int smallScaleColor) {
        this.smallScaleColor = smallScaleColor;
        invalidate();
    }

    public void setMidScaleColor(int midScaleColor) {
        this.midScaleColor = midScaleColor;
        invalidate();
    }

    public void setLargeScaleColor(int largeScaleColor) {
        this.largeScaleColor = largeScaleColor;
    }

    public void setScaleNumColor(int scaleNumColor) {
        this.scaleNumColor = scaleNumColor;
        invalidate();
    }

    public void setResultNumColor(int resultNumColor) {
        this.resultNumColor = resultNumColor;
        invalidate();
    }

    public void setUnit(String unit) {
        this.unit = unit;
        invalidate();
    }

    public void setUnitColor(int unitColor) {
        this.unitColor = unitColor;
        invalidate();
    }

    public void setSmallScaleStroke(int smallScaleStroke) {
        this.smallScaleStroke = smallScaleStroke;
        invalidate();
    }

    public void setMidScaleStroke(int midScaleStroke) {
        this.midScaleStroke = midScaleStroke;
        invalidate();
    }

    public void setLargeScaleStroke(int largeScaleStroke) {
        this.largeScaleStroke = largeScaleStroke;
        invalidate();
    }

    public void setResultNumTextSize(int resultNumTextSize) {
        this.resultNumTextSize = resultNumTextSize;
        invalidate();
    }

    public void setScaleNumTextSize(int scaleNumTextSize) {
        this.scaleNumTextSize = scaleNumTextSize;
        invalidate();
    }

    public void setUnitTextSize(int unitTextSize) {
        this.unitTextSize = unitTextSize;
        invalidate();
    }

    public void setShowScaleResult(boolean showScaleResult) {
        this.showScaleResult = showScaleResult;
        invalidate();
    }

    public void setIsBgRoundRect(boolean bgRoundRect) {
        isBgRoundRect = bgRoundRect;
        invalidate();
    }

    public void setScaleLimit(int scaleLimit) {
        this.scaleLimit = scaleLimit;
        invalidate();
    }
}
