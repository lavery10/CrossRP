package com.criminal.launcher.other;

import android.app.Activity;
import android.os.Handler;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.view.animation.Animation;
import android.view.animation.TranslateAnimation;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.criminal.moscow.R;

public class CustomNotifiers {

    // ===== Обычное уведомление можно оставить как есть =====
    public static void show(Activity activity, String message) {
        // ... (оставляем как было)
    }

    // ===== Уведомление только по клику (без таймера исчезновения) =====
    public static void showWithAction(Activity activity, String message, Runnable onClick) {
        if (activity == null) return;

        LayoutInflater inflater = activity.getLayoutInflater();
        View layout = inflater.inflate(R.layout.custom_notification, null);

        TextView text = layout.findViewById(R.id.message);
        ProgressBar progressBar = layout.findViewById(R.id.progressBar);

        text.setText(message);
        progressBar.setProgress(100); // просто статично

        // Контейнер поверх UI
        ViewGroup root = activity.findViewById(android.R.id.content);
        FrameLayout overlay = new FrameLayout(activity);

        FrameLayout.LayoutParams overlayLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        overlayLp.gravity = Gravity.BOTTOM;

        int bottomMarginPx = (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                50,
                activity.getResources().getDisplayMetrics()
        );
        overlayLp.bottomMargin = bottomMarginPx;

        // Баннер по центру
        FrameLayout.LayoutParams childLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        childLp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;

        overlay.addView(layout, childLp);
        root.addView(overlay, overlayLp);

        // Анимация появления
        Animation slideUp = new TranslateAnimation(0, 0, 120, 0);
        slideUp.setDuration(350);
        slideUp.setInterpolator(activity, android.R.interpolator.fast_out_slow_in);

        Animation fadeIn = new AlphaAnimation(0f, 1f);
        fadeIn.setDuration(350);

        layout.startAnimation(slideUp);
        layout.startAnimation(fadeIn);


        // ==== КЛИК ====
        layout.setOnClickListener(v -> {

            // Анимация клика
            layout.animate()
                    .scaleX(0.96f)
                    .scaleY(0.96f)
                    .alpha(0.9f)
                    .setDuration(90)
                    .withEndAction(() -> {

                        // Анимация исчезновения
                        AlphaAnimation fadeOut = new AlphaAnimation(1f, 0f);
                        fadeOut.setDuration(200);
                        fadeOut.setAnimationListener(new Animation.AnimationListener() {
                            @Override public void onAnimationStart(Animation animation) {}
                            @Override public void onAnimationRepeat(Animation animation) {}
                            @Override
                            public void onAnimationEnd(Animation animation) {
                                if (overlay.getParent() != null) {
                                    root.removeView(overlay);
                                }
                            }
                        });
                        layout.startAnimation(fadeOut);

                        // Вызываем действие
                        if (onClick != null) onClick.run();
                    })
                    .start();
        });
    }
}
