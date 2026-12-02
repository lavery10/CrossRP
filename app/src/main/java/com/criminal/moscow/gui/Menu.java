package com.criminal.moscow.gui;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.criminal.moscow.R;
import com.criminal.moscow.core.Samp;
import com.criminal.moscow.gui.tablet.GameTabletMusic;
import com.criminal.moscow.gui.tablet.TabletBridge;
import com.criminal.moscow.gui.util.Utils;

public class Menu {

    private final Activity activity;
    private final Animation anim;
    private final Handler ui = new Handler(Looper.getMainLooper());

    private ConstraintLayout menuLayout;
    private View speedoView;
    private int prevSpeedoVisibility = View.GONE;
    private boolean tabletWatchRunning = false;

    public static native void sendRPC(int type, byte[] str, int action);

    public Menu(Activity activity) {
        this.activity = activity;
        this.anim = AnimationUtils.loadAnimation(activity, R.anim.button_click);
        this.menuLayout = activity.findViewById(R.id.menu_layout);

        setupUI();
        Utils.HideLayout(menuLayout, false);
    }

    /** Инициализация всех кнопок */
    private void setupUI() {
        // Кнопка выхода
        ImageView btnClose = activity.findViewById(R.id.btn_close);
        if (btnClose != null) btnClose.setOnClickListener(v -> close());

        // Центральные кнопки
        setButtonClick(R.id.btn_person, 1);
        setButtonClick(R.id.btn_tablet, 2);
        setButtonClick(R.id.btn_inventory, 3);
        setButtonClick(R.id.btn_org, 4);
        setButtonClick(R.id.btn_family, 5);
        setButtonClick(R.id.btn_vehicle, 7);
        setButtonClick(R.id.btn_report, 8);
        setButtonClick(R.id.btn_shop, 9);
        setButtonClick(R.id.btn_animations, 11);
        setButtonClick(R.id.btn_players, 12);
        setButtonClick(R.id.btn_settings, 13);

        // Нижние кнопки
        LinearLayout btnQuests = activity.findViewById(R.id.btn_quests);
        if (btnQuests != null) {
            btnQuests.setOnClickListener(v -> {
                v.startAnimation(anim);
                sendSimpleRPC(15); // можно изменить ID под квесты
            });
        }

        LinearLayout btnPromocode = activity.findViewById(R.id.btn_promocode);
        if (btnPromocode != null) {
            btnPromocode.setOnClickListener(v -> {
                v.startAnimation(anim);
                sendSimpleRPC(16); // можно изменить ID под промокоды
            });
        }
    }

    /** Привязка действия к кнопке */
    private void setButtonClick(int buttonId, int rpcId) {
        View btn = activity.findViewById(buttonId);
        if (btn == null) return;

        btn.setOnClickListener(v -> {
            v.startAnimation(anim);
            ui.postDelayed(() -> {
                if (rpcId == 2) {
                    openTabletLikeHud();
                } else {
                    sendSimpleRPC(rpcId);
                    close();
                }
            }, 300);
        });
    }

    /** Открыть планшет с блокировкой HUD */
    private void openTabletLikeHud() {
        Utils.HideLayout(menuLayout, true);
        Samp.getInstance().togglePlayer(0);

        ui.post(() -> {
            try {
                GameTabletMusic.updateActivity(activity);
                TabletBridge.toggle();
                startTabletWatch();
            } catch (Throwable t) {
                Log.e("Menu", "Ошибка при открытии планшета", t);
            }
        });
    }

    private void startTabletWatch() {
        if (tabletWatchRunning) return;
        tabletWatchRunning = true;

        ui.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!GameTabletMusic.isVisible()) {
                    View hud = activity.findViewById(R.id.hud);
                    if (hud != null) hud.setVisibility(View.VISIBLE);
                    setSpeedoVisible(true);
                    tabletWatchRunning = false;
                } else {
                    ui.postDelayed(this, 200);
                }
            }
        }, 200);
    }

    private View resolveSpeedoView() {
        if (speedoView != null) return speedoView;
        speedoView = activity.findViewById(R.id.speedometer_main_layout);
        return speedoView;
    }

    private void setSpeedoVisible(boolean visible) {
        View v = resolveSpeedoView();
        if (v == null) return;
        if (visible) {
            v.setVisibility(prevSpeedoVisibility == View.INVISIBLE ? View.INVISIBLE : View.VISIBLE);
        } else {
            prevSpeedoVisibility = v.getVisibility();
            v.setVisibility(View.GONE);
        }
    }

    /** Показать меню игрока */
    public void show() {
        View hud = activity.findViewById(R.id.hud);
        if (hud != null) hud.setVisibility(View.GONE);
        setSpeedoVisible(false);
        Utils.ShowLayout(menuLayout, true);
    }

    /** Закрыть меню и вернуть HUD */
    public void close() {
        View hud = activity.findViewById(R.id.hud);
        if (hud != null) hud.setVisibility(View.VISIBLE);
        setSpeedoVisible(true);
        Utils.HideLayout(menuLayout, true);
        Samp.getInstance().togglePlayer(0);
    }

    /** Вспомогательная отправка RPC */
    private void sendSimpleRPC(int id) {
        try {
            sendRPC(1, String.valueOf(id).getBytes("windows-1251"), id);
        } catch (Exception e) {
            Log.e("Menu", "sendRPC failed", e);
        }
    }
}
