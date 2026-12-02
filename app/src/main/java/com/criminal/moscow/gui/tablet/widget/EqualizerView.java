package com.criminal.moscow.gui.tablet.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Choreographer;
import android.view.View;
import android.util.AttributeSet;

import androidx.annotation.Nullable;

import java.util.Random;

/**
 * Эквалайзер без ValueAnimator — собственный цикл отрисовки на Choreographer.
 * Не зависит от системного "Animator duration scale".
 *
 * API:
 *   start()  — запустить
 *   pause()  — остановить, но оставить видимым (легкий fade)
 *   stop()   — полностью остановить и скрыть
 */
public class EqualizerView extends View implements Choreographer.FrameCallback {

    // Параметры внешнего вида (можно смело менять)
    private int    barCount           = 18;        // количество столбиков
    private float  barSpacingDp       = 2f;        // зазор между столбиками
    private float  barCornerRadiusDp  = 2.5f;      // скругление
    private int    barColor           = 0xFF2D7FFF;// цвет
    private float  minHeightRatio     = 0.12f;     // мин. высота столбика (0..1)
    private float  lerpSpeed          = 0.15f;     // скорость «подползания» к цели за кадр
    private int    targetMinMs        = 350;       // как часто менять цель (случайно)
    private int    targetMaxMs        = 850;

    // Внутренние поля
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect  = new RectF();
    private final Random rnd  = new Random();

    private float[] heights;      // текущие высоты [0..1]
    private float[] targets;      // целевые высоты [0..1]
    private long[]  nextChangeAt; // время (ns) следующей смены цели
    private boolean running = false;

    public EqualizerView(Context ctx) { super(ctx); init(); }
    public EqualizerView(Context ctx, @Nullable AttributeSet attrs) { super(ctx, attrs); init(); }
    public EqualizerView(Context ctx, @Nullable AttributeSet attrs, int defStyleAttr) { super(ctx, attrs, defStyleAttr); init(); }

    private void init() {
        setWillNotDraw(false);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(barColor);
        allocateArrays();
    }

    private void allocateArrays() {
        heights      = new float[barCount];
        targets      = new float[barCount];
        nextChangeAt = new long[barCount];
        long now = System.nanoTime();
        for (int i = 0; i < barCount; i++) {
            float start = minHeightRatio + rnd.nextFloat() * (1f - minHeightRatio);
            heights[i] = start;
            targets[i] = randomTarget();
            nextChangeAt[i] = now + randomIntervalNs();
        }
    }

    private float randomTarget() {
        return minHeightRatio + rnd.nextFloat() * (1f - minHeightRatio);
    }

    private long randomIntervalNs() {
        int ms = targetMinMs + rnd.nextInt(Math.max(1, targetMaxMs - targetMinMs));
        return ms * 1_000_000L;
    }

    // Публичные настройки
    public void setBarColor(int color) { barColor = color; paint.setColor(color); invalidate(); }
    public void setBarCount(int count) {
        if (count < 3) count = 3;
        barCount = count;
        allocateArrays();
        invalidate();
    }

    @Override protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stop();
    }

    // ====== Жизненный цикл анимации ======
    public void start() {
        if (running) return;
        running = true;
        setVisibility(VISIBLE);
        setAlpha(1f);
        Choreographer.getInstance().postFrameCallback(this);
    }

    public void pause() {
        if (!running) return;
        running = false;
        Choreographer.getInstance().removeFrameCallback(this);
        animate().alpha(0.25f).setDuration(150).start();
    }

    public void stop() {
        running = false;
        Choreographer.getInstance().removeFrameCallback(this);
        setAlpha(1f);
        setVisibility(INVISIBLE);
    }

    @Override
    public void doFrame(long frameTimeNanos) {
        if (!running) return;

        // обновляем цели + подползание к ним
        for (int i = 0; i < barCount; i++) {
            if (frameTimeNanos >= nextChangeAt[i]) {
                targets[i] = randomTarget();
                nextChangeAt[i] = frameTimeNanos + randomIntervalNs();
            }
            float h = heights[i];
            float t = targets[i];
            h += (t - h) * lerpSpeed;
            heights[i] = clamp01(h);
        }

        invalidate();
        Choreographer.getInstance().postFrameCallback(this);
    }

    private float clamp01(float v) { return v < 0f ? 0f : (v > 1f ? 1f : v); }

    // ====== Отрисовка ======
    @Override
    protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w = getWidth(), h = getHeight();
        if (w <= 0 || h <= 0) return;

        float spacing = dp(barSpacingDp);
        float totalSpacing = spacing * (barCount - 1);
        float barWidth = (w - totalSpacing) / barCount;
        float radius = dp(barCornerRadiusDp);

        for (int i = 0; i < barCount; i++) {
            float x = i * (barWidth + spacing);
            float ratio = Math.max(minHeightRatio, Math.min(1f, heights[i]));
            float barH = ratio * h;
            rect.set(x, h - barH, x + barWidth, h);
            c.drawRoundRect(rect, radius, radius, paint);
        }
    }

    // ====== utils ======
    private int dp(float v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }
}
