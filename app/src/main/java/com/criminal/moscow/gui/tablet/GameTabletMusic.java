//////////////////////////////////////
/// Created by Cross on 12.09.2025////
//////////////////////////////////////


package com.criminal.moscow.gui.tablet;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;

import com.criminal.moscow.gui.tablet.model.Track;

public class GameTabletMusic {
    private static Activity sActivity;
    private static TabletMusicUI sUI;
    private static boolean sVisible = false;


    public static void init(Activity activity) {
        sActivity = activity;
    }

    public static void updateActivity(Activity activity) {
        if (activity == null) return;
        sActivity = activity;
        runOnUi(() -> {
            if (sUI != null) sUI.rebindActivity(activity);
        });
    }

    // Источник истины — сам UI
    public static boolean isVisible() {
        return sUI != null && sUI.isVisible();
    }

    public GameTabletMusic() {
    }

    public static void nativeStopBoombox() {
    }

    public static void nativeStartBoombox(String link) {
    }

    public void show() {
        runOnUi(() -> {
            ensureUI();
            sUI.show();
            sVisible = true;
            bringToFrontSafe();
        });
    }

    public void hide() {
        runOnUi(() -> {
            if (sUI != null) sUI.hide();
            sVisible = false;
        });
    }

    public void destroy() {
        runOnUi(() -> {
            if (sUI != null) {
                sUI.destroy();
                sUI = null;
            }
            sVisible = false;
        });
    }

    public static boolean onBackPressed() {
        if (isVisible()) {
            runOnUi(() -> {
                if (sUI != null) sUI.hide();
                sVisible = false;
            });
            return true;
        }
        return false;
    }

    // ── helpers ────────────────────────────────────────────────
    private static void ensureUI() {
        if (sUI == null) {
            if (sActivity == null)
                throw new IllegalStateException("GameTabletMusic.init(activity) not called");
            sUI = new TabletMusicUI(sActivity);
        } else {
            sUI.rebindActivity(sActivity);
        }
    }

    private static void runOnUi(Runnable r) {
        if (sActivity == null) return;
        if (android.os.Looper.myLooper() == android.os.Looper.getMainLooper()) r.run();
        else sActivity.runOnUiThread(r);
    }

    private static void bringToFrontSafe() {
        try {
            if (sUI != null) {
                View root = sUI.getRoot();
                if (root != null) {
                    root.post(() -> {
                        root.setElevation(10000f);
                        root.setTranslationZ(10000f);
                        ViewParent p = root.getParent();
                        if (p instanceof ViewGroup) {
                            ((ViewGroup) p).bringChildToFront(root);
                            root.requestLayout();
                            root.invalidate();
                        }
                    });
                }
            }
        } catch (Throwable ignored) {
        }
    }
}
//////////////////////////////////////
/// Created by Cross on 12.09.2025////
//////////////////////////////////////