// Echo Cross
// Telegram: @tasjJson
package com.criminal.moscow.gui.mobilemenu;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import com.criminal.moscow.R;
import com.criminal.moscow.core.Samp;
import com.criminal.moscow.gui.util.Utils;

public class PauseManager {

    public native void initPause();
    public native void initMap();
    public native void closeMap();

    private final Activity activity;

    private View pauseRoot;
    private View btnReport, btnSettings, btnMap, btnContinue;
    private TextView timerText, titleText;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private long pauseStart;

    private Animation clickAnim;
    private Animation titlePulse;

    private View mapBackOverlay;
    private boolean mapOpened = false;

    public PauseManager(Activity activity) {
        this.activity = activity;
        initPause();

        pauseRoot = LayoutInflater.from(activity)
                .inflate(R.layout.test_pause_layout, null, false);

        ViewGroup uiRoot = activity.findViewById(R.id.ui_layout);
        uiRoot.addView(pauseRoot);

        pauseRoot.setVisibility(View.GONE);
        pauseRoot.setElevation(9000f);

        timerText = pauseRoot.findViewById(R.id.timeText);
        titleText = pauseRoot.findViewById(R.id.titleText);

        btnReport   = pauseRoot.findViewById(R.id.btnReport);
        btnSettings = pauseRoot.findViewById(R.id.btnSettings);
        btnMap      = pauseRoot.findViewById(R.id.btnMap);
        btnContinue = pauseRoot.findViewById(R.id.btnContinue);

        clickAnim  = AnimationUtils.loadAnimation(activity, R.anim.button_click);
        titlePulse = AnimationUtils.loadAnimation(activity, R.anim.pause_title_pulse);

        bindButtons();
    }

    private void bindButtons() {

        btnReport.setOnClickListener(v -> v.startAnimation(clickAnim));

        btnSettings.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            Samp.getInstance().showSettings();
        });

        btnMap.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            openMap();
        });

        btnContinue.setOnClickListener(v -> {
            v.startAnimation(clickAnim);
            closeAll();
        });
    }

    /* ===== SHOW PAUSE ===== */

    public void show() {
        activity.runOnUiThread(() -> {
            Samp.getInstance().setPauseState(true);
            Samp.getInstance().togglePlayer(1);

            pauseStart = System.currentTimeMillis();

            pauseRoot.setVisibility(View.VISIBLE);
            pauseRoot.bringToFront();
            pauseRoot.requestLayout();
            pauseRoot.invalidate();

            handler.removeCallbacks(timerTick);
            handler.post(timerTick);

            titleText.startAnimation(titlePulse);
        });
    }

    private final Runnable timerTick = new Runnable() {
        @Override
        public void run() {
            long sec = (System.currentTimeMillis() - pauseStart) / 1000;
            timerText.setText(String.format("%02d:%02d", sec / 60, sec % 60));
            handler.postDelayed(this, 1000);
        }
    };

    /* ===== MAP ===== */

    private void openMap() {
        if (mapOpened) return;

        mapOpened = true;

        pauseRoot.setVisibility(View.INVISIBLE);
        handler.removeCallbacks(timerTick);

        initMap();
        showMapBack();
    }

    private void showMapBack() {
        ViewGroup root = activity.findViewById(R.id.ui_layout);

        mapBackOverlay = LayoutInflater.from(activity)
                .inflate(R.layout.map_overlay_back, null, false);

        root.addView(mapBackOverlay);
        mapBackOverlay.bringToFront();

        View back = mapBackOverlay.findViewById(R.id.map_back_btn);
        back.setOnClickListener(v -> {
            v.startAnimation(clickAnim);

            root.removeView(mapBackOverlay);
            mapBackOverlay = null;

            closeMap();
            mapOpened = false;

            show();
        });
    }

    /* ===== CLOSE ALL ===== */

    public void closeAll() {
        handler.removeCallbacks(timerTick);
        titleText.clearAnimation();

        pauseRoot.setVisibility(View.GONE);

        Samp.getInstance().setPauseState(false);
        Samp.getInstance().togglePlayer(0);
    }
}
