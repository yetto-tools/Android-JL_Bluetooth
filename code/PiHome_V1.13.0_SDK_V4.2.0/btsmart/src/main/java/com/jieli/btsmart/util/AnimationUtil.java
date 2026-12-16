package com.jieli.btsmart.util;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.FlingAnimation;
import androidx.dynamicanimation.animation.FloatPropertyCompat;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import com.jieli.bluetooth.utils.JL_Log;


/**
 * @ClassName: AnimationUtil
 * @Description: description of the Java class's purpose
 * @Author: ZhangHuanMing
 * @CreateDate: 2020/9/23 14:56
 */
public class AnimationUtil {
    private static final String TAG = AnimationUtil.class.getSimpleName();

    public static void parabolaAnimation(ViewGroup parentParentView, View srcView, View targetView, ImageView animView, DynamicAnimation.OnAnimationEndListener endListener) {
        parabolaAnimation(parentParentView, srcView, targetView, animView, null, null, null, endListener);
    }

    /**
     * Parabolic animation of a View
     *
     * @param parentParentView the ViewGroup that must contain both the start view and the target view
     * @param srcView          the view the animation starts from
     * @param targetView       target view
     * @param animView         the View that performs the animation; a full copy of srcView
     * @param frictionF        friction of the parabolic animation, not of the scaling animation (default: 0.4f)
     * @param maxScaleF        maximum scale of the elastic animation (note: MaxScale must be greater than the final scale, greater than MinScale, and greater than StartScale)
     * @param startFlingScaleF starting scale of the parabolic animation (the change goes from srcView's current scale -> MaxScale -> targetView's scale); the parabolic animation starts when the scale reaches this value
     * @param endListener      callback when the parabolic animation ends
     * @return none
     * @description Throws a view from its current position to the target view's position. It uses a scaling animation; once the scaling animation reaches a certain scale, X- and Y-axis fling animations are run.
     * srcView's size is treated as scale = 1
     * Note: currently only shrinking has a spring animation and a parabolic animation
     *              growing: no spring animation, has a parabolic animation
     *              scale unchanged: no spring animation, has a parabolic animation
     */
    public static void parabolaAnimation(ViewGroup parentParentView, View srcView, View targetView, ImageView animView, Float frictionF, Float maxScaleF, Float startFlingScaleF, DynamicAnimation.OnAnimationEndListener endListener) {
        float friction = 0.4f;
        float startFlingScale = 1f;
        if (null != frictionF) {
            friction = frictionF;
        }
        if (null != startFlingScaleF) {
            startFlingScale = startFlingScaleF;
        }
        float scaleWidth = (float) targetView.getWidth() / (float) srcView.getWidth();//Size ratio of the final view to the starting view (width and height)
        float scaleHeight = (float) targetView.getHeight() / (float) srcView.getHeight();
        float scale = Math.min(scaleHeight, scaleWidth);
        float maxScale;
        if (scale > 1) {//Size increases
            maxScale = scale + 0.2f;
        } else if (scale == 1) {//Size unchanged
            maxScale = 1.2f;
        } else {//Size decreases
            maxScale = 1.2f;
        }
        if (null != maxScaleF) {
            maxScale = maxScaleF;
        }
        int scaleWidthDValue = srcView.getWidth() - targetView.getWidth();//Width and height difference between the starting and final views
        int scaleHeightDValue = srcView.getHeight() - targetView.getHeight();
        int[] srcViewLocation = new int[2];//Coordinates of the starting view
        final boolean[] isCallbackOnce = {true};//Call back only once
        final boolean[] isShowOnce = {true};//Run the parabolic animation only once
        int[] targetViewLocation = new int[2];//Coordinates of the target view
        targetView.getLocationInWindow(targetViewLocation);
        srcView.getLocationInWindow(srcViewLocation);
        int startXPosition = srcViewLocation[0];
        int startYPosition = srcViewLocation[1];
        int endXPosition = targetViewLocation[0];
        int endYPosition = targetViewLocation[1];
        int[] parentViewLocation = new int[2];//Coordinates of the container ViewGroup
        int parentParentViewPaddingStart = parentParentView.getPaddingStart();
        int parentParentViewPaddingTop = parentParentView.getPaddingTop();
        parentParentView.getLocationInWindow(parentViewLocation);
        if ((startYPosition - parentViewLocation[1]) < 0) {//If the starting view's position (Y) is beyond the container, it can only start from the container's position
            startYPosition = parentViewLocation[1];
            JL_Log.d(TAG, "startYPosition - parentViewLocation[1]) < 0");
        }
        if ((startXPosition - parentViewLocation[0]) < 0) {
            startXPosition = parentViewLocation[0];
            JL_Log.d(TAG, "(startXPosition - parentViewLocation[0]) < 0");
        }
//        ImageView imageView = new ImageView(context);
//        Glide.with(this.getContext()).load(url).transform(new CenterInside(), new GlideRoundTransform(7)).error(R.drawable.ic_radio_placeholder).into(imageView);
        if (parentParentView instanceof ConstraintLayout) {
            JL_Log.d(TAG, "parentParentView instanceof ConstraintLayout");
            ConstraintLayout.LayoutParams layoutParams = new ConstraintLayout.LayoutParams(srcView.getWidth(), srcView.getHeight());
            layoutParams.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
            layoutParams.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
            layoutParams.setMargins(startXPosition - parentViewLocation[0] - parentParentViewPaddingStart, startYPosition - parentViewLocation[1] - parentParentViewPaddingTop, 0, 0);
            parentParentView.addView(animView, layoutParams);
        } else if (parentParentView instanceof RelativeLayout) {
            JL_Log.d(TAG, "parentParentView instanceof RelativeLayout");
            RelativeLayout.LayoutParams layoutParams = new RelativeLayout.LayoutParams(srcView.getWidth(), srcView.getHeight());
            layoutParams.addRule(RelativeLayout.ALIGN_PARENT_TOP);
            layoutParams.addRule(RelativeLayout.ALIGN_PARENT_START);
            layoutParams.setMargins(startXPosition - parentViewLocation[0] - parentParentViewPaddingStart, startYPosition - parentViewLocation[1] - parentParentViewPaddingTop, 0, 0);
            parentParentView.addView(animView, layoutParams);
        } else {
            JL_Log.d(TAG, "parentParentView instanceof OtherLayout");
            ViewGroup.MarginLayoutParams layoutParams = new ViewGroup.MarginLayoutParams(srcView.getWidth(), srcView.getHeight());
            layoutParams.setMargins(startXPosition - parentViewLocation[0] - parentParentViewPaddingStart, startYPosition - parentViewLocation[1] - parentParentViewPaddingTop, 0, 0);
            parentParentView.addView(animView, layoutParams);
        }
        //Scaling animation;
        FloatPropertyCompat<View> scaleProperty = new FloatPropertyCompat<View>("scale") {
            @Override
            public float getValue(View object) {
                return object.getScaleX();
            }

            @Override
            public void setValue(View object, float value) {
                object.setScaleX(value);
                object.setScaleY(value);
            }
        };
        SpringAnimation stretchAnimation =
                new SpringAnimation(animView, scaleProperty);
        stretchAnimation.setMaxValue(/*1.1f*//*1 / scale*/maxScale);//Set the maximum size for the spring animation,
        stretchAnimation.setMinimumVisibleChange(
                DynamicAnimation.MIN_VISIBLE_CHANGE_SCALE);
        SpringForce force = new SpringForce(scale);
        force.setDampingRatio(SpringForce.DAMPING_RATIO_NO_BOUNCY)//Damping ratio
                .setStiffness(SpringForce.STIFFNESS_VERY_LOW);//Stiffness

        stretchAnimation.setSpring(force)//Set the spring as the animation effect
                .setStartVelocity(10);//Starting velocity (smaller value means faster)
        int finalStartXPosition = startXPosition;
        int finalStartYPosition = startYPosition;
        float finalFriction = friction;
        float finalStartFlingScale = startFlingScale;
        stretchAnimation.addUpdateListener((animation, value, velocity) -> {
            boolean isStartFlingAnim;
            if (scale > 1) {//Size increases
                isStartFlingAnim = value > finalStartFlingScale;
            } else if (scale == 1) {//Size unchanged
                isStartFlingAnim = true;
            } else {//Size decreases
                isStartFlingAnim = value < finalStartFlingScale;
            }

            if (isStartFlingAnim/*value < 1f*/ && isShowOnce[0]) {
                animation.setStartVelocity(1);
                isShowOnce[0] = false;
                //X-axis animation of the parabola
                //Y-axis animation of the parabola
                final boolean[] animationXEnd = {false};
                final boolean[] animationYEnd = {false};
                int startVelocityX;
                int minValueX = 0;
                int maxValueX = 0;
                int startVelocityY;
                int minValueY = 0;
                int maxValueY = 0;
                int dValueX = endXPosition - (finalStartXPosition + scaleWidthDValue / 2);
                int baseVelocityX = 0;
                int baseVelocityY = 0;
                if (dValueX > 0) {
                    maxValueX = dValueX;
                    startVelocityX = 3 * dValueX + baseVelocityX;
                } else {
                    minValueX = dValueX;
                    startVelocityX = 3 * dValueX - baseVelocityX;
                }
                int dValueY = endYPosition - (finalStartYPosition + scaleHeightDValue / 2);
                if (dValueY > 0) {
                    maxValueY = dValueY;
                    startVelocityY = 3 * dValueY + baseVelocityY;
                } else {
                    minValueY = dValueY;
                    startVelocityY = 3 * dValueY - baseVelocityY;
                }
                FlingAnimation flingAnimationX = new FlingAnimation(animView, DynamicAnimation.TRANSLATION_X);
                flingAnimationX.setStartVelocity(startVelocityX)
                        .setMinValue(minValueX)
                        .setMaxValue(maxValueX)
                        .setFriction(finalFriction)
                        .addEndListener((animation12, canceled, value12, velocity12) -> {
                            if (isCallbackOnce[0]) {
                                isCallbackOnce[0] = false;
                                endListener.onAnimationEnd(animation12, canceled, value12, velocity12);
                            }
                            if (dValueX == dValueY || animationYEnd[0]) {
                                parentParentView.removeView(animView);
                            }
                            animationXEnd[0] = true;
                        })
                        .start();
                FlingAnimation flingAnimationY = new FlingAnimation(animView, DynamicAnimation.TRANSLATION_Y);
                flingAnimationY.setStartVelocity(startVelocityY)
                        .setMinValue(minValueY)
                        .setMaxValue(maxValueY)
                        .setFriction(finalFriction)
                        .addEndListener((animation1, canceled, value1, velocity1) -> {
                            if (isCallbackOnce[0]) {
                                isCallbackOnce[0] = false;
                                endListener.onAnimationEnd(animation1, canceled, value1, velocity1);
                            }
                            if (dValueX == dValueY || animationXEnd[0]) {
                                parentParentView.removeView(animView);
                            }
                            animationYEnd[0] = true;
                        })
                        .start();
            }
        });
        stretchAnimation.start();//Start animation
    }

}
