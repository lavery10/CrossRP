package com.criminal.moscow.gui.util;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

import androidx.annotation.ColorInt;
import androidx.annotation.Nullable;

public class AnimatedProgressBar extends View {

    // --- public API ---
    public void setProgress(int value) { setTargetProgress(value); }
    public int  getProgress()          { return targetProgress; }

    public void setProgressColor(@ColorInt int color) { mainColor = color; filledPaint.setColor(color); innerPaint.setColor(color); invalidate(); }
    public int  getProgressColor()                    { return mainColor; }

    public void setTrackColor(@ColorInt int color)    { emptyPaint.setColor(color); invalidate(); }
    public @ColorInt int getTrackColor()              { return emptyPaint.getColor(); }

    /** Угол начала (по умолчанию -90 = сверху) */
    public void setStartAngle(float angle) { this.startAngle = angle; invalidate(); }
    public float getStartAngle()           { return startAngle; }

    /** Угол зазора между сегментами (по умолчанию 10°) */
    public void setGapAngle(float angle)   { this.gapAngle = angle; invalidate(); }
    public float getGapAngle()             { return gapAngle; }

    /** Кол-во сегментов (по умолчанию 4) */
    public void setSegments(int count)     { this.segments = Math.max(1, count); invalidate(); }
    public int  getSegments()              { return segments; }

    /** Толщина кольца. Если 0 — берётся 3% от меньшей стороны. */
    public void setStrokeWidthPx(float px) {
        customStrokeWidth = Math.max(0f, px);
        applyStroke();
        invalidate();
    }
    public float getStrokeWidthPx()        { return customStrokeWidth; }

    // --- internal state ---
    private int   targetProgress = 100;
    private float animatedProgress = 100f;

    private float customStrokeWidth = 0f;      // 0 = авто (3% от размера)
    private @ColorInt int mainColor = 0xFFFF0000; // красный по умолчанию

    private float startAngle = -90f;  // 270°
    private float gapAngle   = 10f;
    private int   segments   = 4;

    private final Paint filledPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint emptyPaint  = new Paint(Paint.ANTI_ALIAS_FLAG);

    private ValueAnimator progressAnimator;

    public AnimatedProgressBar(Context context) {
        this(context, null);
    }
    public AnimatedProgressBar(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }
    public AnimatedProgressBar(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        // базовые кисти
        filledPaint.setStyle(Paint.Style.STROKE);
        filledPaint.setStrokeCap(Paint.Cap.ROUND);
        filledPaint.setColor(mainColor);

        innerPaint.setStyle(Paint.Style.STROKE);
        innerPaint.setStrokeCap(Paint.Cap.ROUND);
        innerPaint.setColor(mainColor);

        emptyPaint.setStyle(Paint.Style.STROKE);
        emptyPaint.setStrokeCap(Paint.Cap.ROUND);
        emptyPaint.setColor(Color.TRANSPARENT); // «дорожка» по умолчанию прозрачная

        setLayerType(LAYER_TYPE_HARDWARE, null);

        // Цвет можно прокинуть через android:tag="#RRGGBB"
        Object tagObj = getTag();
        if (tagObj != null) {
            try {
                int parsed = Color.parseColor(tagObj.toString());
                setProgressColor(parsed);
            } catch (IllegalArgumentException ignored) {}
        }
    }

    private void applyStroke() {
        float sw = customStrokeWidth;
        if (sw <= 0f) {
            // авто: 3% от меньшей стороны
            float min = Math.min(getWidth(), getHeight());
            sw = min * 0.03f;
        }
        filledPaint.setStrokeWidth(sw);
        innerPaint.setStrokeWidth(Math.max(1f, sw - 1f)); // тонкая «подсветка» внутри
        emptyPaint.setStrokeWidth(sw);
    }

    public void setTargetProgress(int value) {
        int v = Math.max(0, Math.min(100, value));
        if (v != targetProgress) {
            targetProgress = v;
            animateProgressTo(v);
        }
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        applyStroke();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();

        float radius = (Math.min(w, h) / 2f) - (filledPaint.getStrokeWidth() / 2f);
        float cx = w / 2f;
        float cy = h / 2f;

        RectF oval = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);

        // рисуем прогресс кусками
        float progressLeft = animatedProgress; // 0..100
        float sweepPerSector = (360f - (gapAngle * segments)) / segments; // сколько «занимает» один сектор
        float perSectorPercent = 100f / segments;

        float angle = startAngle;
        for (int i = 0; i < segments; i++) {
            float sectorFillPct = progressLeft >= perSectorPercent
                    ? 1f
                    : Math.max(0f, progressLeft / perSectorPercent);

            // трек (если нужен, можно сделать непрониц.) – сейчас прозрачный
            if (emptyPaint.getColor() != Color.TRANSPARENT) {
                canvas.drawArc(oval, angle, sweepPerSector, false, emptyPaint);
            }

            if (sectorFillPct > 0f) {
                float sweep = sweepPerSector * sectorFillPct;
                float start = angle;
                canvas.drawArc(oval, start, sweep, false, filledPaint);
                canvas.drawArc(oval, start, sweep, false, innerPaint); // тонкая «подсветка»
            }

            progressLeft -= perSectorPercent;
            angle += sweepPerSector + gapAngle;
        }
    }

    private void animateProgressTo(float newTarget) {
        if (progressAnimator != null) progressAnimator.cancel();

        float delta = Math.abs(newTarget - animatedProgress);
        long duration = (delta < 5f) ? 100L : (delta < 20f) ? 300L : 500L;

        ValueAnimator va = ValueAnimator.ofFloat(animatedProgress, newTarget);
        va.setDuration(duration);
        va.setInterpolator(new DecelerateInterpolator());
        va.addUpdateListener(a -> {
            animatedProgress = (Float) a.getAnimatedValue();
            invalidate();
        });
        va.start();
        progressAnimator = va;
    }

    @Override protected void onDetachedFromWindow() {
        if (progressAnimator != null) progressAnimator.cancel();
        super.onDetachedFromWindow();
    }
}
