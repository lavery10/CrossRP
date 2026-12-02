package com.criminal.moscow.gui.util;

import android.animation.ValueAnimator;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.*;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

import com.criminal.moscow.R;

public class CircularProgressBar extends View {

    private float progress = 0f;
    private float max = 100f;
    private float startAngle = -90f; // 270° = сверху

    private @ColorInt int progressColor = Color.RED;
    private @ColorInt int trackColor = 0x22FFFFFF;

    private float progressWidthPx;
    private float trackWidthPx;

    private boolean roundedCaps = true;
    private boolean useGradient = false;
    private @ColorInt int gradientStart = Color.RED;
    private @ColorInt int gradientEnd = Color.MAGENTA;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arcBounds = new RectF();
    private SweepGradient sweepGradient;
    private Matrix gradientMatrix = new Matrix();

    public CircularProgressBar(Context context) {
        this(context, null);
    }

    public CircularProgressBar(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CircularProgressBar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        // defaults
        progressWidthPx = dp(2.5f);
        trackWidthPx = dp(2.5f);

        if (attrs != null) {
            TypedArray a = context.obtainStyledAttributes(attrs, R.styleable.CircularProgressBar);
            progress = a.getFloat(R.styleable.CircularProgressBar_cpb_progress, progress);
            max = a.getFloat(R.styleable.CircularProgressBar_cpb_max, max);
            startAngle = a.getFloat(R.styleable.CircularProgressBar_cpb_startAngle, startAngle);
            progressColor = a.getColor(R.styleable.CircularProgressBar_cpb_progressColor, progressColor);
            trackColor = a.getColor(R.styleable.CircularProgressBar_cpb_trackColor, trackColor);
            progressWidthPx = a.getDimension(R.styleable.CircularProgressBar_cpb_progressWidth, progressWidthPx);
            trackWidthPx = a.getDimension(R.styleable.CircularProgressBar_cpb_trackWidth, trackWidthPx);
            roundedCaps = a.getBoolean(R.styleable.CircularProgressBar_cpb_roundedCaps, true);
            useGradient = a.getBoolean(R.styleable.CircularProgressBar_cpb_useGradient, false);
            gradientStart = a.getColor(R.styleable.CircularProgressBar_cpb_gradientStartColor, gradientStart);
            gradientEnd = a.getColor(R.styleable.CircularProgressBar_cpb_gradientEndColor, gradientEnd);
            a.recycle();
        }

        setupPaints();
        setLayerType(LAYER_TYPE_HARDWARE, null);
    }

    private void setupPaints() {
        // трек
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(trackWidthPx);
        trackPaint.setColor(trackColor);
        trackPaint.setStrokeCap(roundedCaps ? Paint.Cap.ROUND : Paint.Cap.BUTT);

        // прогресс
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(progressWidthPx);
        progressPaint.setStrokeCap(roundedCaps ? Paint.Cap.ROUND : Paint.Cap.BUTT);
        progressPaint.setColor(progressColor);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        float inset = Math.max(progressWidthPx, trackWidthPx) / 2f + getPaddingLeft();
        arcBounds.set(inset,
                inset,
                w - inset - getPaddingRight(),
                h - inset - getPaddingBottom());

        if (useGradient) {
            sweepGradient = new SweepGradient(
                    w / 2f, h / 2f,
                    new int[]{gradientStart, gradientEnd},
                    new float[]{0f, 1f});
            progressPaint.setShader(sweepGradient);
        } else {
            progressPaint.setShader(null);
            progressPaint.setColor(progressColor);
        }
        updateGradientRotation();
    }

    private void updateGradientRotation() {
        if (sweepGradient != null) {
            gradientMatrix.reset();
            gradientMatrix.postRotate(startAngle, getWidth() / 2f, getHeight() / 2f);
            sweepGradient.setLocalMatrix(gradientMatrix);
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        // полный круг трека
        canvas.drawArc(arcBounds, 0f, 360f, false, trackPaint);

        // дуга прогресса
        float sweep = (max <= 0f ? 0f : (progress / max) * 360f);
        canvas.drawArc(arcBounds, startAngle, sweep, false, progressPaint);
    }

    // ========= публичные API =========

    public void setProgress(float value) {
        setProgress(value, false, 250);
    }

    public void setProgress(float value, boolean animate, long durationMs) {
        value = clamp(value, 0f, max);
        if (!animate) {
            this.progress = value;
            invalidate();
            return;
        }
        final float start = this.progress;
        ValueAnimator va = ValueAnimator.ofFloat(start, value);
        va.setDuration(durationMs);
        va.addUpdateListener(a -> {
            this.progress = (float) a.getAnimatedValue();
            invalidate();
        });
        va.start();
    }

    public float getProgress() { return progress; }

    public void setMax(float max) {
        this.max = Math.max(1f, max);
        invalidate();
    }

    public void setStartAngle(float startAngle) {
        this.startAngle = startAngle;
        updateGradientRotation();
        invalidate();
    }

    public void setProgressColor(@ColorInt int color) {
        this.progressColor = color;
        if (!useGradient) {
            progressPaint.setColor(color);
            invalidate();
        }
    }

    public void setTrackColor(@ColorInt int color) {
        this.trackColor = color;
        trackPaint.setColor(color);
        invalidate();
    }

    public void setProgressWidth(float dpVal) {
        this.progressWidthPx = dp(dpVal);
        progressPaint.setStrokeWidth(progressWidthPx);
        requestLayout(); // изменится inset
        invalidate();
    }

    public void setTrackWidth(float dpVal) {
        this.trackWidthPx = dp(dpVal);
        trackPaint.setStrokeWidth(trackWidthPx);
        requestLayout();
        invalidate();
    }

    public void setRoundedCaps(boolean rounded) {
        this.roundedCaps = rounded;
        trackPaint.setStrokeCap(rounded ? Paint.Cap.ROUND : Paint.Cap.BUTT);
        progressPaint.setStrokeCap(rounded ? Paint.Cap.ROUND : Paint.Cap.BUTT);
        invalidate();
    }

    public void setGradient(@ColorInt int start, @ColorInt int end) {
        this.useGradient = true;
        this.gradientStart = start;
        this.gradientEnd = end;
        requestLayout(); // пересоберём градиент в onSizeChanged
        invalidate();
    }

    public void disableGradient() {
        this.useGradient = false;
        progressPaint.setShader(null);
        progressPaint.setColor(progressColor);
        invalidate();
    }

    // ========= utils =========
    private float dp(float v) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    private static float clamp(float v, float min, float max) {
        return Math.max(min, Math.min(max, v));
    }
}
