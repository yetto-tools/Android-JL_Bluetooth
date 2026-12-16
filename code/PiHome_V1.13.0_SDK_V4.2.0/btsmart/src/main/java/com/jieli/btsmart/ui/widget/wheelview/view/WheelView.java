package com.jieli.btsmart.ui.widget.wheelview.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.os.Handler;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.GestureDetector;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;

import com.jieli.btsmart.R;
import com.jieli.btsmart.ui.widget.wheelview.adapter.WheelAdapter;
import com.jieli.btsmart.ui.widget.wheelview.interfaces.IPickerViewData;
import com.jieli.btsmart.ui.widget.wheelview.listener.LoopViewGestureListener;
import com.jieli.btsmart.ui.widget.wheelview.listener.OnItemSelectedListener;
import com.jieli.btsmart.ui.widget.wheelview.timer.InertiaTimerTask;
import com.jieli.btsmart.ui.widget.wheelview.timer.MessageHandler;
import com.jieli.btsmart.ui.widget.wheelview.timer.SmoothScrollTimerTask;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

/**
 * 3D wheel control
 */
public class WheelView extends View {

    public enum ACTION { // Tap, fling (to the end), and drag events
        CLICK, FLING, DAGGLE
    }

    public enum DividerType { // Divider line type
        FILL, WRAP, CIRCLE
    }

    private static final String[] TIME_NUM = {"00", "01", "02", "03", "04", "05", "06", "07", "08", "09"};

    private DividerType dividerType;//Divider line type

    private Context context;
    private Handler handler;
    private GestureDetector gestureDetector;
    private OnItemSelectedListener onItemSelectedListener;

    private boolean isOptions = false;
    private boolean isCenterLabel = true;

    // Timer mTimer;
    private ScheduledExecutorService mExecutor = Executors.newSingleThreadScheduledExecutor();
    private ScheduledFuture<?> mFuture;

    private Paint paintOuterText;
    private Paint paintCenterText;
    private Paint paintIndicator;

    private WheelAdapter adapter;

    private String label;//Additional unit
    private int textSize;//Option text size
    private int maxTextWidth;
    private int maxTextHeight;
    private int textXOffset;
    private float itemHeight;//Row height


    private Typeface typeface =Typeface.DEFAULT;;
    private int textColorOut;
    private int textColorCenter;
    private int dividerColor;
    private int dividerWidth;

    // Item spacing multiplier
    private float lineSpacingMultiplier = 1.6F;
    private boolean isLoop;

    // Y coordinate of the first line
    private float firstLineY;
    //Y coordinate of the second line
    private float secondLineY;
    //Y coordinate for drawing the middle label
    private float centerY;

    //Current total scroll height (y)
    private float totalScrollY;

    //Initialize the default selected item
    private int initPosition;

    //Index of the selected item
    private int selectedItem;
    private int preCurrentIndex;

    // Number of items to draw; the first and last items are actually compressed to 0% on the Y axis, so the number of visible items is actually 9
    private int itemsVisible = 11;

    private int measuredHeight;// WheelView control height
    private int measuredWidth;// WheelView control width

    // Radius
    private int radius;

    private int mOffset = 0;
    private float previousY = 0;
    private long startTime = 0;

    // Changing this value changes the fling speed
    private static final int VELOCITY_FLING = 5;
    private int widthMeasureSpec;

    private int mGravity = Gravity.CENTER;
    private int drawCenterContentStart = 0;//Start position for drawing the selected text in the middle
    private int drawOutContentStart = 0;//Start position for drawing non-middle text
    private static final float SCALE_CONTENT = 0.8F;//Non-middle text uses this to control its height, flattening it to create a 3D illusion
    private float CENTER_CONTENT_OFFSET;//Offset

    private boolean isAlphaGradient = false; //Opacity gradient

    private int dividerMore = -12;

    public WheelView(Context context) {
        this(context, null);
    }

    public WheelView(Context context, AttributeSet attrs) {
        super(context, attrs);


//        textSize = getResources().getDimensionPixelSize(R.dimen.pickerview_textsize);//Default size
        final float fontScale = context.getResources().getDisplayMetrics().scaledDensity;
        textSize = (int) (16 * fontScale + 0.5f);


        DisplayMetrics dm = getResources().getDisplayMetrics();
        float density = dm.density; // Screen density ratio (0.75/1.0/1.5/2.0/3.0)

        if (density < 1) {//Adapt to different densities
            CENTER_CONTENT_OFFSET = 2.4F;
        } else if (1 <= density && density < 2) {
            CENTER_CONTENT_OFFSET = 4.0F;
        } else if (2 <= density && density < 3) {
            CENTER_CONTENT_OFFSET = 6.0F;
        } else if (density >= 3) {
            CENTER_CONTENT_OFFSET = density * 2.5F;
        }

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.wheelview, 0, 0);
            mGravity = a.getInt(R.styleable.wheelview_gravity, Gravity.CENTER);
            textColorOut = a.getColor(R.styleable.wheelview_textColorOut, 0xFFa8a8a8);
            textColorCenter = a.getColor(R.styleable.wheelview_textColorCenter, 0xFF2a2a2a);
            dividerColor = a.getColor(R.styleable.wheelview_dividerColor, 0xFFd5d5d5);
            dividerWidth = a.getDimensionPixelSize(R.styleable.wheelview_wDividerWidth, 2);
            textSize = a.getDimensionPixelOffset(R.styleable.wheelview_wTextSize, textSize);
            lineSpacingMultiplier = a.getFloat(R.styleable.wheelview_lineSpacingMultiplier, lineSpacingMultiplier);
            a.recycle();//Release memory
        }

        judgeLineSpace();
        initLoopView(context);
    }

    /**
     * Check whether the spacing is between 1.0 and 4.0
     */
    private void judgeLineSpace() {
        if (lineSpacingMultiplier < 1.0f) {
            lineSpacingMultiplier = 1.0f;
        } else if (lineSpacingMultiplier > 4.0f) {
            lineSpacingMultiplier = 4.0f;
        }
    }

    private void initLoopView(Context context) {
        this.context = context;
        handler = new MessageHandler(this);
        gestureDetector = new GestureDetector(context, new LoopViewGestureListener(this));
        gestureDetector.setIsLongpressEnabled(false);
        isLoop = true;

        totalScrollY = 0;
        initPosition = -1;
        initPaints();
    }

    private void initPaints() {
        paintOuterText = new Paint();
        paintOuterText.setColor(textColorOut);
        paintOuterText.setAntiAlias(true);
        paintOuterText.setTypeface(typeface);
        paintOuterText.setTextSize(textSize);

        paintCenterText = new Paint();
        paintCenterText.setColor(textColorCenter);
        paintCenterText.setAntiAlias(true);
        paintCenterText.setTextScaleX(1.1F);
        paintCenterText.setTypeface(typeface);
        paintCenterText.setTextSize(textSize);

        paintIndicator = new Paint();
        paintIndicator.setColor(dividerColor);
        paintIndicator.setAntiAlias(true);
        paintIndicator.setStrokeCap(Paint.Cap.ROUND);
        paintIndicator.setStrokeWidth(dividerWidth);

        setLayerType(LAYER_TYPE_SOFTWARE, null);
    }


    private void reMeasure() {//Re-measure
        if (adapter == null) {
            return;
        }
        measureTextWidthHeight();

        //Semicircle circumference = item height × (number of items − 1)
        int halfCircumference = (int) (itemHeight * (itemsVisible - 1));
        //Divide the full circle's circumference by PI to get the diameter; this diameter is used as the control's total height
        measuredHeight = (int) ((halfCircumference * 2) / Math.PI);
        //Compute the radius
        radius = (int) (halfCircumference / Math.PI);
        //Control width; weight is supported here
        measuredWidth = MeasureSpec.getSize(widthMeasureSpec);
        //Compute the baseline Y position of the two horizontal lines and the selected-item paint
        firstLineY = (measuredHeight - itemHeight) / 2.0F;
        secondLineY = (measuredHeight + itemHeight) / 2.0F;
        centerY = secondLineY - (itemHeight - maxTextHeight) / 2.0f - CENTER_CONTENT_OFFSET;

        //Initial position of the displayed item
        if (initPosition == -1) {
            if (isLoop) {
                initPosition = (adapter.getItemsCount() + 1) / 2;
            } else {
                initPosition = 0;
            }
        }
        preCurrentIndex = initPosition;
    }

    /**
     * Compute the width and height of the text with the maximum length
     */
    private void measureTextWidthHeight() {
        Rect rect = new Rect();
        for (int i = 0; i < adapter.getItemsCount(); i++) {
            String s1 = getContentText(adapter.getItem(i));
            paintCenterText.getTextBounds(s1, 0, s1.length(), rect);

            int textWidth = rect.width();
            if (textWidth > maxTextWidth) {
                maxTextWidth = textWidth;
            }
        }
        paintCenterText.getTextBounds("\u661F\u671F", 0, 2, rect); // Character of the weekday (used as the standard height)
        maxTextHeight = rect.height() + 2;
        itemHeight = lineSpacingMultiplier * maxTextHeight;
    }

    public void smoothScroll(ACTION action) {//Smooth scroll implementation
        cancelFuture();
        if (action == ACTION.FLING || action == ACTION.DAGGLE) {
            mOffset = (int) ((totalScrollY % itemHeight + itemHeight) % itemHeight);
            if ((float) mOffset > itemHeight / 2.0F) {//If it exceeds half the item height, scroll to the next item
                mOffset = (int) (itemHeight - (float) mOffset);
            } else {
                mOffset = -mOffset;
            }
        }
        //When stopping, the position may be offset and not always stop exactly in the middle; move the text back to the middle here
        mFuture = mExecutor.scheduleWithFixedDelay(new SmoothScrollTimerTask(this, mOffset), 0, 10, TimeUnit.MILLISECONDS);
    }

    public final void scrollBy(float velocityY) {//Scroll inertia implementation
        cancelFuture();
        mFuture = mExecutor.scheduleWithFixedDelay(new InertiaTimerTask(this, velocityY), 0, VELOCITY_FLING, TimeUnit.MILLISECONDS);
    }

    public void cancelFuture() {
        if (mFuture != null && !mFuture.isCancelled()) {
            mFuture.cancel(true);
            mFuture = null;
        }
    }

    /**
     * Set whether to scroll cyclically
     *
     * @param cyclic whether to loop
     */
    public final void setCyclic(boolean cyclic) {
        isLoop = cyclic;
    }

    public final void setTypeface(Typeface font) {
        typeface = font;
        paintOuterText.setTypeface(typeface);
        paintCenterText.setTypeface(typeface);
    }

    public final void setTextSize(float size) {
        if (size > 0.0F) {
            textSize = (int) (context.getResources().getDisplayMetrics().density * size);
            paintOuterText.setTextSize(textSize);
            paintCenterText.setTextSize(textSize);
        }
    }

    public final void setCurrentItem(int currentItem) {
        //Without this line, when the wheelView is not visible its values default to 0, which makes the retrieved time wrong
        this.selectedItem = currentItem;
        this.initPosition = currentItem;
        totalScrollY = 0;//Return to the top; otherwise resetting setCurrentItem would offset the position and show data at the wrong place
        invalidate();
    }

    public final void setOnItemSelectedListener(OnItemSelectedListener OnItemSelectedListener) {
        this.onItemSelectedListener = OnItemSelectedListener;
    }

    public final void setAdapter(WheelAdapter adapter) {
        this.adapter = adapter;
        reMeasure();
        invalidate();
    }

    public void setItemsVisibleCount(int visibleCount) {
        if (visibleCount % 2 == 0) {
            visibleCount += 1;
        }
        this.itemsVisible = visibleCount + 2; //First and last item
    }

    public void setAlphaGradient(boolean alphaGradient) {
        isAlphaGradient = alphaGradient;
    }

    public final WheelAdapter getAdapter() {
        return adapter;
    }

    public final int getCurrentItem() {
        // return selectedItem;
        if (adapter == null) {
            return 0;
        }
        if (isLoop && (selectedItem < 0 || selectedItem >= adapter.getItemsCount())) {
            return Math.max(0, Math.min(Math.abs(Math.abs(selectedItem) - adapter.getItemsCount()), adapter.getItemsCount() - 1));
        }
        return Math.max(0, Math.min(selectedItem, adapter.getItemsCount() - 1));
    }

    public final void onItemSelected() {
        if (onItemSelectedListener != null) {
            postDelayed(new Runnable() {
                @Override
                public void run() {
                    onItemSelectedListener.onItemSelected(getCurrentItem());
                }
            }, 0L);//Changed the previous 200 ms delay to 0: the scroll has already stopped and the callback to the outer layer must not be delayed
        }
    }


    public void setDividerMore(int dividerMore) {
        this.dividerMore = dividerMore;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (adapter == null) {
            return;
        }
//        canvas.drawColor(Color.RED);
        //initPosition out of bounds causes an incorrect preCurrentIndex value
        initPosition = Math.min(Math.max(0, initPosition), adapter.getItemsCount() - 1);

        //Divide the scrolled Y height by the row item height to get how many items were scrolled (the change count)
        //Scroll offset value, used to record how many items were scrolled
        int change = (int) (totalScrollY / itemHeight);
        // Log.d("change", "" + change);

        try {
            //The actual pre-selected item during scrolling (the item that passed the middle position) = position before the scroll + relative scroll position
            preCurrentIndex = initPosition + change % adapter.getItemsCount();

        } catch (ArithmeticException e) {
            Log.e("WheelView", "出错了！adapter.getItemsCount() == 0，联动数据不匹配");
        }
        if (!isLoop) {//Non-cyclic case
            if (preCurrentIndex < 0) {
                preCurrentIndex = 0;
            }
            if (preCurrentIndex > adapter.getItemsCount() - 1) {
                preCurrentIndex = adapter.getItemsCount() - 1;
            }
        } else {//Cyclic
            if (preCurrentIndex < 0) {//For example: if the total is 5 and preCurrentIndex = -1, then in cyclic terms preCurrentIndex is just above 0, i.e. position 4
                preCurrentIndex = adapter.getItemsCount() + preCurrentIndex;
            }
            if (preCurrentIndex > adapter.getItemsCount() - 1) {//Same logic as above; work it out yourself
                preCurrentIndex = preCurrentIndex - adapter.getItemsCount();
            }
        }
        //Related to scroll smoothness: the total scroll distance modulo each item's height gives the offset of the cell for this item, since scrolling is not cell by cell and each item does not necessarily scroll into its corresponding rect
        float itemHeightOffset = (totalScrollY % itemHeight);


        //Draw the two middle horizontal lines
        if (dividerType == DividerType.WRAP) {//Line length wraps the content only
            float startX;
            float endX;

            if (TextUtils.isEmpty(label)) {//Case where the label is hidden
                startX = (measuredWidth - maxTextWidth) / 2 - dividerMore;
            } else {
                startX = (measuredWidth - maxTextWidth) / 4 - dividerMore;
            }

            if (startX <= 0) {//If it exceeds the edge of the WheelView
                startX = 10;
            }
            endX = measuredWidth - startX;
//            Log.e("sen", "startX=" + startX + "\tendX=" + endX + "\twidth=" + measuredWidth + "\tmaxTextWidth=" + maxTextWidth);

//            int x = (measuredWidth - maxTextWidth) / 2;
//            RectF r = new RectF(x, firstLineY, measuredWidth - x, secondLineY);
//            canvas.drawRect(r, paintIndicator);


            canvas.drawLine(startX, firstLineY, endX, firstLineY, paintIndicator);
            canvas.drawLine(startX, secondLineY, endX, secondLineY, paintIndicator);
//            canvas.drawLine(10, secondLineY - 10, measuredWidth - 10, secondLineY - 10, paintIndicator);

        } else if (dividerType == DividerType.CIRCLE) {
            //Divider line is in a circle shape
            paintIndicator.setStyle(Paint.Style.STROKE);

            paintIndicator.setStrokeWidth(dividerWidth);
            float startX;
            float endX;
            if (TextUtils.isEmpty(label)) {//Case where the label is hidden
                startX = (measuredWidth - maxTextWidth) / 2f - dividerMore;
            } else {
                startX = (measuredWidth - maxTextWidth) / 4f - dividerMore;
            }
            if (startX <= 0) {//If it exceeds the edge of the WheelView
                startX = 10;
            }
            endX = measuredWidth - startX;
            //The radius is always computed from the larger of width and height
            float radius = Math.max((endX - startX), itemHeight) / 1.8f;
            canvas.drawCircle(measuredWidth / 2f, measuredHeight / 2f, radius, paintIndicator);
        } else {
            canvas.drawLine(0.0F, firstLineY, measuredWidth, firstLineY, paintIndicator);
            canvas.drawLine(0.0F, secondLineY, measuredWidth, secondLineY, paintIndicator);
        }

        //Mode showing only the selected item's label; draw it if the label text is not empty
        if (!TextUtils.isEmpty(label) && isCenterLabel) {
            //Draw the text aligned right with a gap
            int drawRightContentStart = measuredWidth - getTextWidth(paintCenterText, label);
            canvas.drawText(label, drawRightContentStart - CENTER_CONTENT_OFFSET, centerY, paintCenterText);
        }

        // Set the value of each element in the array
        int counter = 0;
        while (counter < itemsVisible) {
            Object showText;
            int index = preCurrentIndex - (itemsVisible / 2 - counter);//Index value: the item currently in the middle of the control is treated as the middle of the data source; compute the index relative to the source data

            //Check whether cyclic: if cyclic, the data source also uses a position relative to the cycle to fetch the item; if not cyclic, positions beyond the data source are filled with empty strings, which creates blank items with no data on screen
            if (isLoop) {
                index = getLoopMappingIndex(index);
                showText = adapter.getItem(index);
            } else if (index < 0) {
                showText = "";
            } else if (index > adapter.getItemsCount() - 1) {
                showText = "";
            } else {
                showText = adapter.getItem(index);
            }

            canvas.save();
            // Arc length L = itemHeight * counter - itemHeightOffset
            // Compute the angle in radians α = L / r (arc length / radius) [0, π]
            double radian = ((itemHeight * counter - itemHeightOffset)) / radius;
            // Convert radians to degrees (rotate the semicircle 90° to the right around the Y axis so it lies in the first and fourth quadrants)
            // angle [-90°,90°]
            float angle = (float) (90D - (radian / Math.PI) * 180D);//The first item starts at 90° and gradually decreases to -90°

            // Computed values may deviate slightly; make sure nothing outside −90° to 90° is drawn
            if (angle > 90F || angle < -90F) {
                canvas.restore();
            } else {
                //Get the content text
                String contentText;
                //If every item shows its label and both the item content and the label are not empty
                if (!isCenterLabel && !TextUtils.isEmpty(label) && !TextUtils.isEmpty(getContentText(showText))) {
                    contentText = getContentText(showText) + label;
                } else {
                    contentText = getContentText(showText);
                }
                // Compute the deviation coefficient from the current angle, used when drawing to control the text's horizontal shift, opacity and tilt.
                float offsetCoefficient = (float) Math.pow(Math.abs(angle) / 90f, 2.2);

                reMeasureTextSize(contentText);
                //Compute the drawing start position
                measuredCenterContentStart(contentText);
                measuredOutContentStart(contentText);
                float translateY = (float) (radius - Math.cos(radian) * radius - (Math.sin(radian) * maxTextHeight) / 2D);
                //Change the canvas origin based on Math.sin(radian), then scale the canvas so the text height scales, creating an arc-shaped 3D parallax
                canvas.translate(0.0F, translateY);
                if (translateY <= firstLineY && maxTextHeight + translateY >= firstLineY) {
                    // Item passes the first line
                    canvas.save();
                    canvas.clipRect(0, 0, measuredWidth, firstLineY - translateY);
                    canvas.scale(1.0F, (float) Math.sin(radian) * SCALE_CONTENT);
                    setOutPaintStyle(offsetCoefficient, angle);
                    canvas.drawText(contentText, drawOutContentStart, maxTextHeight, paintOuterText);
                    canvas.restore();
                    canvas.save();
                    canvas.clipRect(0, firstLineY - translateY, measuredWidth, (int) (itemHeight));
                    canvas.scale(1.0F, (float) Math.sin(radian) * 1.0F);
                    canvas.drawText(contentText, drawCenterContentStart, maxTextHeight - CENTER_CONTENT_OFFSET, paintCenterText);
                    canvas.restore();
                } else if (translateY <= secondLineY && maxTextHeight + translateY >= secondLineY) {
                    // Item passes the second line
                    canvas.save();
                    canvas.clipRect(0, 0, measuredWidth, secondLineY - translateY);
                    canvas.scale(1.0F, (float) Math.sin(radian) * 1.0F);
                    canvas.drawText(contentText, drawCenterContentStart, maxTextHeight - CENTER_CONTENT_OFFSET, paintCenterText);
                    canvas.restore();
                    canvas.save();
                    canvas.clipRect(0, secondLineY - translateY, measuredWidth, (int) (itemHeight));
                    canvas.scale(1.0F, (float) Math.sin(radian) * SCALE_CONTENT);
                    setOutPaintStyle(offsetCoefficient, angle);
                    canvas.drawText(contentText, drawOutContentStart, maxTextHeight, paintOuterText);
                    canvas.restore();
                } else if (translateY >= firstLineY && maxTextHeight + translateY <= secondLineY) {
                    // Middle item
                    // canvas.clipRect(0, 0, measuredWidth, maxTextHeight);
                    //Center the text
                    float Y = maxTextHeight - CENTER_CONTENT_OFFSET;//Because converting the arc angle rounds down, the angle is slightly off, and the paint baseline sits high, so an offset correction is needed
                    canvas.drawText(contentText, drawCenterContentStart, Y, paintCenterText);
                    //Set the selected item
                    selectedItem = preCurrentIndex - (itemsVisible / 2 - counter);
                } else {
                    // Other items
                    canvas.save();
                    canvas.clipRect(0, 0, measuredWidth, (int) (itemHeight));
                    canvas.scale(1.0F, (float) Math.sin(radian) * SCALE_CONTENT);
                    setOutPaintStyle(offsetCoefficient, angle);
                    // Control the horizontal offset distance of the text
                    canvas.drawText(contentText, drawOutContentStart + textXOffset * offsetCoefficient, maxTextHeight, paintOuterText);
                    canvas.restore();
                }
                canvas.restore();
                paintCenterText.setTextSize(textSize);
            }
            counter++;
        }
    }

    //Set the text tilt angle and opacity
    private void setOutPaintStyle(float offsetCoefficient, float angle) {
        // Control the text tilt angle
        float DEFAULT_TEXT_TARGET_SKEW_X = 0.5f;
        int multiplier = 0;
        if (textXOffset > 0) {
            multiplier = 1;
        } else if (textXOffset < 0) {
            multiplier = -1;
        }
        paintOuterText.setTextSkewX(multiplier * (angle > 0 ? -1 : 1) * DEFAULT_TEXT_TARGET_SKEW_X * offsetCoefficient);

        // Control the opacity
        int alpha = isAlphaGradient ? (int) ((90F - Math.abs(angle)) / 90f * 255) : 255;
        // Log.d("WheelView", "alpha:" + alpha);
        paintOuterText.setAlpha(alpha);
    }

    /**
     * reset the size of the text Let it can fully display
     *
     * @param contentText item text content.
     */
    private void reMeasureTextSize(String contentText) {
        Rect rect = new Rect();
        paintCenterText.getTextBounds(contentText, 0, contentText.length(), rect);
        int width = rect.width();
        int size = textSize;
        while (width > measuredWidth) {
            size--;
            //Set the text size between the two horizontal lines
            paintCenterText.setTextSize(size);
            paintCenterText.getTextBounds(contentText, 0, contentText.length(), rect);
            width = rect.width();
        }
        //Set the text size outside the two horizontal lines
        paintOuterText.setTextSize(size);
    }


    //Recursively compute the corresponding index
    private int getLoopMappingIndex(int index) {
        if (index < 0) {
            index = index + adapter.getItemsCount();
            index = getLoopMappingIndex(index);
        } else if (index > adapter.getItemsCount() - 1) {
            index = index - adapter.getItemsCount();
            index = getLoopMappingIndex(index);
        }
        return index;
    }

    /**
     * Get the data source being displayed
     *
     * @param item data resource
     * @return the corresponding displayed string
     */
    private String getContentText(Object item) {
        if (item == null) {
            return "";
        } else if (item instanceof IPickerViewData) {
            return ((IPickerViewData) item).getPickerViewText();
        } else if (item instanceof Integer) {
            //If it is an integer, keep at least two digits.
            return getFixNum((int) item);
        }
        return item.toString();
    }

    private String getFixNum(int timeNum) {
        return timeNum >= 0 && timeNum < 10 ? TIME_NUM[timeNum] : String.valueOf(timeNum);
    }

    private void measuredCenterContentStart(String content) {
        Rect rect = new Rect();
        paintCenterText.getTextBounds(content, 0, content.length(), rect);
        switch (mGravity) {
            case Gravity.CENTER://Center the displayed content
                if (isOptions || label == null || label.equals("") || !isCenterLabel) {
                    drawCenterContentStart = measuredWidth / 2;//(int) ((measuredWidth - rect.width()) * 0.5);
                    paintCenterText.setTextAlign(Paint.Align.CENTER);
                } else {//When only the middle label is shown, shift the time picker content slightly to the left to leave space for the unit label
                    drawCenterContentStart = (int) ((measuredWidth - rect.width()) * 0.25);
                }
                break;
            case Gravity.LEFT:
                drawCenterContentStart = 0;
                break;
            case Gravity.RIGHT://Add the offset
                drawCenterContentStart = measuredWidth - rect.width() - (int) CENTER_CONTENT_OFFSET;
                break;
        }
    }

    private void measuredOutContentStart(String content) {
        Rect rect = new Rect();
        paintOuterText.getTextBounds(content, 0, content.length(), rect);
        switch (mGravity) {
            case Gravity.CENTER:
                if (isOptions || label == null || label.equals("") || !isCenterLabel) {
//                    drawOutContentStart = (int) ((measuredWidth - rect.width()) * 0.5);
                    drawOutContentStart = measuredWidth / 2;
                    paintOuterText.setTextAlign(Paint.Align.CENTER);
                } else {//When only the middle label is shown, shift the time picker content slightly to the left to leave space for the unit label
                    drawOutContentStart = (int) ((measuredWidth - rect.width()) * 0.25);
                }
                break;
            case Gravity.LEFT:
                drawOutContentStart = 0;
                break;
            case Gravity.RIGHT:
                drawOutContentStart = measuredWidth - rect.width() - (int) CENTER_CONTENT_OFFSET;
                break;
        }
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        this.widthMeasureSpec = widthMeasureSpec;
        reMeasure();
        setMeasuredDimension(measuredWidth, measuredHeight);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        boolean eventConsumed = gestureDetector.onTouchEvent(event);
        boolean isIgnore = false;//When sliding past the boundary, stop drawing the UI.

        float top = -initPosition * itemHeight;
        float bottom = (adapter.getItemsCount() - 1 - initPosition) * itemHeight;
        float ratio = 0.25f;

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                startTime = System.currentTimeMillis();
                cancelFuture();
                previousY = event.getRawY();
                break;

            case MotionEvent.ACTION_MOVE:
                float dy = previousY - event.getRawY();
                previousY = event.getRawY();
                totalScrollY = totalScrollY + dy;

                // Normal mode.
                if (!isLoop) {
                    if ((totalScrollY - itemHeight * ratio < top && dy < 0)
                            || (totalScrollY + itemHeight * ratio > bottom && dy > 0)) {
                        //Nearly at the boundary; set the flag that the boundary was reached
                        totalScrollY -= dy;
                        isIgnore = true;
                    } else {
                        isIgnore = false;
                    }
                }
                break;

            case MotionEvent.ACTION_UP:
            default:
                if (!eventConsumed) {//Event not consumed

                    /**
                     *@describe <About the arc length computation>
                     *
                     * Arc length formula: L = α*R
                     * Inverse cosine formula: arccos(cosα) = α
                     * Because there was a clockwise offset of 90° earlier,
                     * so the actual angle range α2 is: α2 = π/2 − α (α=[0,π], α2=[−π/2, π/2])
                     * Using the sine/cosine identity cosα = sin(π/2 − α)
                     * Substituting gives: cosα = sin(π/2 − α) = sinα2 = (R − y) / R
                     * So the arc length L = arccos(cosα)*R = arccos((R − y) / R)*R
                     */

                    float y = event.getY();
                    double L = Math.acos((radius - y) / radius) * radius;
                    //Half of item 0 is outside the visible area, so itemHeight / 2 must be added
                    int circlePosition = (int) ((L + itemHeight / 2) / itemHeight);
                    float extraOffset = (totalScrollY % itemHeight + itemHeight) % itemHeight;
                    //Arc length already scrolled
                    mOffset = (int) ((circlePosition - itemsVisible / 2) * itemHeight - extraOffset);

                    if ((System.currentTimeMillis() - startTime) > 120) {
                        // Handle drag events
                        smoothScroll(ACTION.DAGGLE);
                    } else {
                        // Handle item tap events
                        smoothScroll(ACTION.CLICK);
                    }
                }
                break;
        }
        if (!isIgnore && event.getAction() != MotionEvent.ACTION_DOWN) {
            invalidate();
        }
        return true;
    }

    public int getItemsCount() {
        return adapter != null ? adapter.getItemsCount() : 0;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public void isCenterLabel(boolean isCenterLabel) {
        this.isCenterLabel = isCenterLabel;
    }

    public void setGravity(int gravity) {
        this.mGravity = gravity;
    }

    public int getTextWidth(Paint paint, String str) { //calculate text width
        int iRet = 0;
        if (str != null && str.length() > 0) {
            int len = str.length();
            float[] widths = new float[len];
            paint.getTextWidths(str, widths);
            for (int j = 0; j < len; j++) {
                iRet += (int) Math.ceil(widths[j]);
            }
        }
        return iRet;
    }

    public void setIsOptions(boolean options) {
        isOptions = options;
    }

    public void setTextColorOut(int textColorOut) {

        this.textColorOut = textColorOut;
        paintOuterText.setColor(this.textColorOut);
    }

    public void setTextColorCenter(int textColorCenter) {
        this.textColorCenter = textColorCenter;
        paintCenterText.setColor(this.textColorCenter);
    }

    public void setTextXOffset(int textXOffset) {
        this.textXOffset = textXOffset;
        if (textXOffset != 0) {
            paintCenterText.setTextScaleX(1.0f);
        }
    }

    public void setDividerWidth(int dividerWidth) {
        this.dividerWidth = dividerWidth;
        paintIndicator.setStrokeWidth(dividerWidth);
    }

    public void setDividerColor(int dividerColor) {
        this.dividerColor = dividerColor;
        paintIndicator.setColor(dividerColor);
    }

    public void setDividerType(DividerType dividerType) {
        this.dividerType = dividerType;
    }

    public void setLineSpacingMultiplier(float lineSpacingMultiplier) {
        if (lineSpacingMultiplier != 0) {
            this.lineSpacingMultiplier = lineSpacingMultiplier;
            judgeLineSpace();
        }
    }

    public boolean isLoop() {
        return isLoop;
    }

    public float getTotalScrollY() {
        return totalScrollY;
    }

    public void setTotalScrollY(float totalScrollY) {
        this.totalScrollY = totalScrollY;
    }

    public float getItemHeight() {
        return itemHeight;
    }

    public int getInitPosition() {
        return initPosition;
    }

    @Override
    public Handler getHandler() {
        return handler;
    }
}