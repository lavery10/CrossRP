package com.criminal.moscow.gui;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;

import androidx.annotation.IdRes;

import com.criminal.moscow.R;
import com.criminal.moscow.gui.stats.StatisticsView;

/**
 * JNI-обёртка/менеджер для экрана "Статистика".
 * ВАЖНО: пакет и класс совпадают с сигнатурой в C++:
 * Java_com_criminal_moscow_gui_StatisticsOverlay_init
 */
public class StatisticsOverlay {

    static {
        try { System.loadLibrary("samp"); } catch (Throwable ignored) {}
    }

    // Именно такой метод ожидает твой C++:
    public static native void init(StatisticsOverlay thiz);

    private final Activity activity;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private View root;                 // корневой view (весь overlay статистики)
    private View statsPanel;           // только контент статистики, который будем VISIBLE/GONE
    private StatisticsView view;       // враппер над вьюхами

    // ID-коды кнопок для JNI (под них сделай case в C++).
    // 1 — уже отправляет /inv у тебя в нативе.
    private static final int BTN_INV       = 1;
    private static final int BTN_UPGRADES  = 2;
    private static final int BTN_FIGHT     = 3;
    private static final int BTN_BUY_VIP   = 4;
    private static final int BTN_TOP_UP    = 5;

    public StatisticsOverlay(Activity activity) {
        this.activity = activity;
        init(this); // регистрируемся в JNI
        attachIfNeeded();
    }

    /** Инфлейтим слой статистики (если ещё не), изначально GONE */
    private void attachIfNeeded() {
        if (root != null) return;

        activity.runOnUiThread(() -> {
            try {
                ViewGroup decor = activity.findViewById(android.R.id.content);
                LayoutInflater inflater = LayoutInflater.from(activity);
                // ВАЖНО: в корне lk_pers.xml желательно visibility="gone"
                root = inflater.inflate(R.layout.lk_pers, decor, false);
                root.setVisibility(View.GONE);
                decor.addView(root);

                view = new StatisticsView(root);
                Log.i("AXL", "STATISTICS: attached");

                // Найдём панель контента статистики. Если в твоём layout есть отдельный контейнер —
                // укажи ему id (например, @id/statsPanel). Если нет — используем root.
                statsPanel = root.findViewById(R.id.statistic_layout);
                if (statsPanel == null) {
                    statsPanel = root; // fallback
                    Log.w("AXL", "STATISTICS: statsPanel not found, fallback to root");
                }

                // Обработчики кнопок (с анимацией и переходом VISIBLE->GONE для statsPanel)
                bindButton(R.id.invBtn,           BTN_INV);
                bindButton(R.id.upgradesButton,   BTN_UPGRADES);
                bindButton(R.id.fightStyleButton, BTN_FIGHT);
                bindButton(R.id.buy_vip_button,   BTN_BUY_VIP);
                bindButton(R.id.topUpBtn,         BTN_TOP_UP);

            } catch (Throwable t) {
                Log.e("AXL", "STATISTICS: attach error", t);
            }
        });
    }

    /** Показать статистику (делаем панель видимой, overlay остаётся вьюхой на экране) */
    public void show() {
        Log.i("AXL", "STATISTICS: show()");
        activity.runOnUiThread(() -> {
            attachIfNeeded();
            if (root != null) {
                root.setVisibility(View.VISIBLE);
                if (statsPanel != null) statsPanel.setVisibility(View.VISIBLE); // показать только контент
                root.bringToFront();
                root.requestLayout();
                root.invalidate();
            }
        });
    }

    /** Скрыть весь overlay статистики (если нужно прям полностью спрятать) */
    public void hide() {
        Log.i("AXL", "STATISTICS: hide()");
        activity.runOnUiThread(() -> {
            if (root != null) root.setVisibility(View.GONE);
        });
    }

    /** Обновить данные (JSON, UTF-8) */
    public void updateJson(String json) {
        Log.i("AXL", "STATISTICS: updateJson len=" + (json == null ? 0 : json.length()));
        activity.runOnUiThread(() -> {
            attachIfNeeded();
            if (view != null && json != null) view.updateJson(json);
        });
    }

    // ================== helpers ==================

    /** Привязывает к кнопке анимацию клика и отправку нужного buttonId в JNI. */
    private void bindButton(@IdRes int viewId, int buttonId) {
        View btn = root.findViewById(viewId);
        if (btn == null) {
            Log.w("AXL", "STATISTICS: button not found in layout: " + viewId);
            return;
        }
        btn.setOnClickListener(v -> {
            animateClick(v);
            // Сразу переключаем контент статистики в GONE (мягкий переход, не закрывая overlay)
            if (statsPanel != null) statsPanel.setVisibility(View.GONE);

            // Отправляем команду на следующий кадр, чтобы лэйаут применил GONE
            mainHandler.postDelayed(() -> sendButtonToNative(buttonId), 16);
        });
    }

    /** Отправка команды в JNI */
    private void sendButtonToNative(int buttonId) {
        try {
            if (view != null) {
                view.clickButton(buttonId);
                Log.i("AXL", "STATISTICS: sent buttonId=" + buttonId);
            }
        } catch (Throwable t) {
            Log.e("AXL", "STATISTICS: sendButtonToNative error", t);
        }
    }

    /** Небольшая анимация клика (скейл туда-обратно). */
    private void animateClick(View v) {
        try {
            v.animate()
                    .scaleX(0.96f)
                    .scaleY(0.96f)
                    .setDuration(80)
                    .setInterpolator(new AccelerateDecelerateInterpolator())
                    .withEndAction(() ->
                            v.animate()
                                    .scaleX(1f)
                                    .scaleY(1f)
                                    .setDuration(90)
                                    .setInterpolator(new AccelerateDecelerateInterpolator())
                                    .start()
                    )
                    .start();
        } catch (Throwable ignored) {
        }
    }
}
