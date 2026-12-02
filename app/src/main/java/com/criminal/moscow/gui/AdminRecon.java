//
// Created by Cross on 17.09.2025.
//
package com.criminal.moscow.gui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.criminal.moscow.R;
import com.google.android.material.button.MaterialButton; // можно удалить, если не используешь

public class AdminRecon {
    private static final int EXIT_BUTTON = 0;
    private static final int STATS_BUTTON = 1;
    private static final int FREEZE_BUTTON = 2;
    private static final int UNFREEZE_BUTTON = 3;
    private static final int SPAWN_BUTTON = 4;
    private static final int SLAP_BUTTON = 5;
    private static final int REFRESH_BUTTON = 6;
    private static final int MUTE_BUTTON = 7;
    private static final int JAIL_BUTTON = 8;
    private static final int KICK_BUTTON = 9;
    private static final int BAN_BUTTON = 10;
    private static final int WARN_BUTTON = 11;
    private static final int NEXT_BUTTON = 12;
    private static final int PREV_BUTTON = 13;
    private static final int FLIP_BUTTON = 14;

    Activity activity;
    TextView re_nickname_text;
    TextView re_id_text;
    ConstraintLayout re_main_layout;
    ConstraintLayout re_exit_butt;
    ConstraintLayout re_stats_button;
    LinearLayout re_freeze_butt;
    LinearLayout re_unfreeze_butt;
    LinearLayout re_spawn_butt;
    LinearLayout re_slap_butt;
    ConstraintLayout re_refresh_button;
    LinearLayout re_mute_button;
    LinearLayout re_jail_butt;
    LinearLayout re_kick_butt;
    LinearLayout re_ban_butt;
    LinearLayout re_warn_butt;
    ImageView re_prev_button;
    ImageView re_next_button;
    LinearLayout re_flip_butt;

    TextView recon_money;
    TextView recon_lvl;
    TextView recon_hp;
    TextView recon_armor;

    TextView tv_ping_badge;
    TextView tv_loss_badge;
    TextView tv_speed_badge;

    public native void init();
    public native void clickButton(int buttonID);
    public native float getClientSpeed(int playerId);

    int currentTargetId = -1;
    android.os.Handler speedHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    boolean speedLoop = false;

    // --- Только управление видимостью при открытии/закрытии кастомной клавы/чата ---
    private volatile boolean isKeyboardOpen = false;
    private boolean reconWasVisibleBeforeKb = false;

    /** Зови из HUD/клавиатуры: true = чат/клава открылись, false = закрылись */
    public void onKeyboardVisibilityChanged(boolean isOpen) {
        activity.runOnUiThread(() -> {
            isKeyboardOpen = isOpen;
            if (isOpen) {
                // запомнили, был ли Recon виден, и спрятали его
                reconWasVisibleBeforeKb = (re_main_layout != null && re_main_layout.getVisibility() == View.VISIBLE);
                if (reconWasVisibleBeforeKb) re_main_layout.setVisibility(View.GONE);
            } else {
                // вернули только если он был открыт до чата
                if (reconWasVisibleBeforeKb) {
                    re_main_layout.setVisibility(View.VISIBLE);
                    re_main_layout.bringToFront();
                }
                reconWasVisibleBeforeKb = false;
            }
        });
    }
    // -------------------------------------------------------------------------------

    public AdminRecon(Activity activity){
        init();

        this.activity = activity;
        recon_money  = activity.findViewById(R.id.recon_money);
        recon_lvl  = activity.findViewById(R.id.recon_lvl);
        recon_hp = activity.findViewById(R.id.recon_hp);
        recon_armor = activity.findViewById(R.id.recon_armor);
        tv_ping_badge = activity.findViewById(R.id.tv_ping_badge);
        tv_loss_badge = activity.findViewById(R.id.tv_loss_badge);
        tv_speed_badge = activity.findViewById(R.id.tv_speed_badge);

        re_main_layout = activity.findViewById(R.id.re_main_layout);
        re_main_layout.setVisibility(View.GONE);

        re_nickname_text = activity.findViewById(R.id.re_nickname_text);
        re_id_text = activity.findViewById(R.id.re_id_text);

        re_flip_butt = activity.findViewById(R.id.re_flip_butt);
        re_flip_butt.setOnClickListener(view -> clickButton(FLIP_BUTTON));

        re_exit_butt = activity.findViewById(R.id.re_exit_butt);
        re_exit_butt.setOnClickListener(view -> clickButton(EXIT_BUTTON));

        re_stats_button = activity.findViewById(R.id.re_stats_button);
        re_stats_button.setOnClickListener(view -> clickButton(STATS_BUTTON));

        re_freeze_butt = activity.findViewById(R.id.re_freeze_butt);
        re_freeze_butt.setOnClickListener(view -> clickButton(FREEZE_BUTTON));

        re_unfreeze_butt = activity.findViewById(R.id.re_unfreeze_butt);
        re_unfreeze_butt.setOnClickListener(view -> clickButton(UNFREEZE_BUTTON));

        re_spawn_butt = activity.findViewById(R.id.re_spawn_butt);
        re_spawn_butt.setOnClickListener(view -> clickButton(SPAWN_BUTTON));

        re_slap_butt = activity.findViewById(R.id.re_slap_butt);
        re_slap_butt.setOnClickListener(view -> clickButton(SLAP_BUTTON));

        re_refresh_button = activity.findViewById(R.id.re_refresh_button);
        re_refresh_button.setOnClickListener(view -> clickButton(REFRESH_BUTTON));

        re_mute_button = activity.findViewById(R.id.re_mute_button);
        re_mute_button.setOnClickListener(view -> clickButton(MUTE_BUTTON));

        re_jail_butt = activity.findViewById(R.id.re_jail_butt);
        re_jail_butt.setOnClickListener(view -> clickButton(JAIL_BUTTON));

        re_kick_butt = activity.findViewById(R.id.re_kick_butt);
        re_kick_butt.setOnClickListener(view -> clickButton(KICK_BUTTON));

        re_ban_butt = activity.findViewById(R.id.re_ban_butt);
        re_ban_butt.setOnClickListener(view -> clickButton(BAN_BUTTON));

        re_warn_butt = activity.findViewById(R.id.re_warn_butt);
        re_warn_butt.setOnClickListener(view -> clickButton(WARN_BUTTON));

        re_prev_button = activity.findViewById(R.id.re_prev_button);
        re_prev_button.setOnClickListener(view -> clickButton(PREV_BUTTON));

        re_next_button = activity.findViewById(R.id.re_next_button);
        re_next_button.setOnClickListener(view -> clickButton(NEXT_BUTTON));
    }

    @SuppressLint("DefaultLocale")
    void show(String nick, int id){
        activity.runOnUiThread(() -> {
            re_nickname_text.setText(nick);
            re_id_text.setText(String.format("%d", id));
            currentTargetId = id;
            if (!speedLoop) { speedLoop = true; speedHandler.post(speedTick); }

            // не лезем поверх во время ввода
            if (!isKeyboardOpen) {
                re_main_layout.setVisibility(View.VISIBLE);
                re_main_layout.bringToFront();
            } else {
                // чат уже открыт — помечаем, что после закрытия надо вернуть Recon
                reconWasVisibleBeforeKb = true;
                re_main_layout.setVisibility(View.GONE);
            }
        });
    }

    void tempToggle(boolean toggle){
        activity.runOnUiThread(() -> {
            if(toggle) {
                // если клава открыта — не показываем, иначе мигать будет
                if (!isKeyboardOpen) {
                    re_main_layout.setVisibility(View.VISIBLE);
                    re_main_layout.bringToFront();
                }
            } else {
                re_main_layout.setVisibility(View.GONE);
            }
        });
    }

    public void setStats(final int money, final int level, final float health, final float armour){
        activity.runOnUiThread(() -> {
            recon_money.setText(String.valueOf(money));
            recon_lvl.setText(String.valueOf(level));
            recon_hp.setText(String.format(java.util.Locale.US, "%.0f", health));
            recon_armor.setText(String.format(java.util.Locale.US, "%.0f", armour));
        });
    }

    public void setNet(final float speedKmhFromServer, final int pingMs, final float lossPct){
        activity.runOnUiThread(() -> {
            // скорость игнорируем (живёт отдельно)
            tv_ping_badge.setText(String.format(java.util.Locale.US, "%d мс", pingMs));
            tv_loss_badge.setText(String.format(java.util.Locale.US, "%.1f%%", lossPct));
        });
    }

    void hide(){
        activity.runOnUiThread(() -> {
            re_main_layout.setVisibility(View.GONE);
            speedLoop = false;
            speedHandler.removeCallbacks(speedTick);
            currentTargetId = -1;
            // сброс флага возврата, чтобы после скрытия не «самовозвращался»
            reconWasVisibleBeforeKb = false;
        });
    }

    private final Runnable speedTick = new Runnable() {
        @Override public void run() {
            if (!speedLoop || currentTargetId < 0) return;
            float kmh = getClientSpeed(currentTargetId);
            setSpeed(kmh); // обновим текст
            speedHandler.postDelayed(this, 100); // ~10 раз/сек
        }
    };

    public void setSpeed(final float speedKmh){
        activity.runOnUiThread(() ->
                tv_speed_badge.setText(String.format(java.util.Locale.US, "%.0f км/ч", speedKmh))
        );
    }
}
