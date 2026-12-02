package com.criminal.launcher.other;

import android.app.Activity;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.criminal.moscow.R;

public class CustomNotifier {

    public static void show(Activity activity, String message) {
        LayoutInflater inflater = LayoutInflater.from(activity);
        final View notifView = inflater.inflate(R.layout.notif, null);

        TextView text = notifView.findViewById(R.id.br_not_text);
        text.setText(message);

        ProgressBar progressBar = notifView.findViewById(R.id.br_not_progress);

        // Длительность жизни уведомления
        final int duration = 3000;
        progressBar.setMax(duration);
        progressBar.setProgress(duration); // начинаем с полной полоски

        // Находим корневой контейнер активити
        ViewGroup root = activity.findViewById(android.R.id.content);
        root.addView(notifView);

        // Анимация появления
        notifView.setTranslationY(300);
        notifView.setAlpha(0f);
        notifView.animate()
                .translationY(0)
                .alpha(1f)
                .setDuration(300)
                .start();

        // Таймер для уменьшения прогресса
        new CountDownTimer(duration, 20) {
            @Override
            public void onTick(long millisUntilFinished) {
                // Уменьшаем прогресс (от полной к нулю)
                progressBar.setProgress((int) millisUntilFinished);
            }

            @Override
            public void onFinish() {
                progressBar.setProgress(0);

                // Анимация скрытия
                notifView.animate()
                        .translationY(300)
                        .alpha(0f)
                        .setDuration(300)
                        .withEndAction(() -> root.removeView(notifView))
                        .start();
            }
        }.start();
    }
}
