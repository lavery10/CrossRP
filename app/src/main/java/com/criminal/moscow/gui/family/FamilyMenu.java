package com.criminal.moscow.gui.family;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.criminal.moscow.R;
import com.criminal.moscow.core.Samp;

import java.text.NumberFormat;
import java.util.Locale;

public class FamilyMenu {

    static { System.loadLibrary("samp"); }

    public native void init(FamilyMenu instance);

    private final FrameLayout rootContainer;
    private final View mainRoot;

    private View exitBtn;
    private View interactionBtn;
    private TextView tvFamilyName;
    private TextView tvCashAmount;
    private TextView tvRepAmount;

    private boolean isVisible = false;
    private boolean isAnimating = false;

    private String currentName = "Без семьи";
    private int currentMoney = 0;
    private int currentReputation = 0;
    private int currentSkinId = 0;
    private int currentPlayerId = -1;  // ✅ добавлен

    @SuppressLint("WrongViewCast")
    public FamilyMenu(Context context) {
        LayoutInflater inflater = LayoutInflater.from(context);

        rootContainer = new FrameLayout(context);
        rootContainer.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));
        rootContainer.setClickable(true);

        mainRoot = inflater.inflate(R.layout.family_menu_layout, rootContainer, false);
        rootContainer.addView(mainRoot);

        mainRoot.setVisibility(View.GONE);
        rootContainer.setVisibility(View.GONE);
        mainRoot.setAlpha(0f);

        exitBtn         = mainRoot.findViewById(R.id.family_small_exit_btn);
        interactionBtn  = mainRoot.findViewById(R.id.family_interaction_btn);
        tvFamilyName    = mainRoot.findViewById(R.id.family_name_text);
        tvCashAmount    = mainRoot.findViewById(R.id.cash_amount);
        tvRepAmount     = mainRoot.findViewById(R.id.rep_amount);

        if (exitBtn != null) {
            exitBtn.setOnClickListener(v -> {
                if (isAnimating) return;
                hideViewWithAnim();
            });
        }

        if (interactionBtn != null) {
            interactionBtn.setOnClickListener(v -> {
                if (isAnimating) return;

                Log.d("FAMILY_MENU", "➡ Открытие FamilyAction (skin=" + currentSkinId +
                        ", id=" + currentPlayerId + ")");

                hideViewWithAnim();

                rootContainer.postDelayed(() -> Samp.getInstance().showFamilyAction(
                        currentName,
                        currentReputation,
                        currentMoney,
                        currentSkinId,
                        currentPlayerId
                ), 250);
            });
        }

        init(this);
        Log.d("FAMILY_MENU", "✅ FamilyMenu initialized");
    }

    /** 🔄 Новый метод — принимает 5 параметров, как в C++ */
    public void setFamilyData(String name, int money, int reputation, int skinId, int playerId) {
        currentPlayerId = playerId;
        applyFamilyData(name, money, reputation, skinId);
        Log.d("FAMILY_MENU", "📌 setFamilyData(5): id=" + playerId);
    }

    /** Старый метод оставлен для совместимости */
    public void setFamilyData(String name, int money, int reputation, int skinId) {
        applyFamilyData(name, money, reputation, skinId);
        Log.d("FAMILY_MENU", "📌 setFamilyData(4) (legacy)");
    }

    /** 🔄 Обновление без reopen */
    public void applyFamilyData(String name, int money, int reputation, int skinId) {
        currentName = (name == null || name.isEmpty()) ? "Без семьи" : name;
        currentMoney = money;
        currentReputation = reputation;
        currentSkinId = skinId;

        if (tvFamilyName != null)
            tvFamilyName.setText(currentName.toUpperCase(Locale.ROOT));

        NumberFormat nf = NumberFormat.getInstance(new Locale("ru", "RU"));
        if (tvCashAmount != null)
            tvCashAmount.setText("₽ " + nf.format(money));
        if (tvRepAmount != null)
            tvRepAmount.setText(nf.format(reputation));

        Log.d("FAMILY_MENU", "🔄 applyFamilyData: money=" + money +
                ", rep=" + reputation + ", skin=" + skinId + ", id=" + currentPlayerId);
    }

    public void showView() {
        if (isVisible || isAnimating) return;

        rootContainer.post(() -> {
            View hud = Samp.getInstance().findViewById(R.id.hud);
            if (hud != null) hud.setVisibility(View.GONE);

            mainRoot.setVisibility(View.VISIBLE);
            rootContainer.setVisibility(View.VISIBLE);

            mainRoot.setAlpha(0f);
            mainRoot.animate()
                    .alpha(1f)
                    .setDuration(250)
                    .setInterpolator(new DecelerateInterpolator())
                    .setListener(new AnimatorListenerAdapter() {
                        @Override public void onAnimationStart(Animator animation) { isAnimating = true; }
                        @Override public void onAnimationEnd(Animator animation) {
                            isVisible = true;
                            isAnimating = false;
                        }
                    });
        });
    }

    public void hideViewWithAnim() {
        if (!isVisible || isAnimating) return;

        rootContainer.post(() -> {
            mainRoot.animate()
                    .alpha(0f)
                    .setDuration(200)
                    .setInterpolator(new DecelerateInterpolator())
                    .setListener(new AnimatorListenerAdapter() {
                        @Override public void onAnimationStart(Animator animation) { isAnimating = true; }
                        @Override public void onAnimationEnd(Animator animation) {
                            mainRoot.setVisibility(View.GONE);
                            rootContainer.setVisibility(View.GONE);

                            View hud = Samp.getInstance().findViewById(R.id.hud);
                            if (hud != null) hud.setVisibility(View.VISIBLE);

                            isVisible = false;
                            isAnimating = false;
                        }
                    });
        });
    }

    public View getRoot() {
        return rootContainer;
    }
}
