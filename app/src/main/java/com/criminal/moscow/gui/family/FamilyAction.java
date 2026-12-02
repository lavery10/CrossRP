package com.criminal.moscow.gui.family;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.criminal.moscow.R;
import com.criminal.moscow.SnapShot;
import com.criminal.moscow.core.Samp;

import org.ini4j.Wini;

import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * FamilyAction — меню взаимодействия семьи.
 * Показывает данные семьи, ник игрока, ID игрока и снапшот персонажа.
 */
public class FamilyAction {

    private final FrameLayout rootContainer;
    private final View mainRoot;

    private TextView tvFamilyName;
    private TextView tvCashAmount;
    private TextView tvRepAmount;
    private TextView tvCharacterName;
    private TextView tvCharacterId;
    private ImageButton closeBtn;
    private ImageView snapshotView;

    private boolean isVisible = false;
    private boolean isAnimating = false;

    private String currentName;
    private int currentMoney;
    private int currentReputation;
    private int currentSkinId;
    private int currentPlayerId;

    private String playerNickname = "Безымянный";

    /** ✅ Конструктор с поддержкой playerId */
    public FamilyAction(Context context, String name, int reputation, int money, int skinId, int playerId) {
        this.currentSkinId = skinId;
        this.currentPlayerId = playerId;

        LayoutInflater inflater = LayoutInflater.from(context);

        rootContainer = new FrameLayout(context);
        rootContainer.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
        ));
        rootContainer.setClickable(true);

        mainRoot = inflater.inflate(R.layout.family_menu_action, rootContainer, false);
        rootContainer.addView(mainRoot);

        mainRoot.setVisibility(View.GONE);
        rootContainer.setVisibility(View.GONE);
        mainRoot.setAlpha(0f);

        tvFamilyName    = mainRoot.findViewById(R.id.family_name_text);
        tvCashAmount    = mainRoot.findViewById(R.id.cash_amount);
        tvRepAmount     = mainRoot.findViewById(R.id.rep_amount);
        tvCharacterName = mainRoot.findViewById(R.id.character_name);
        tvCharacterId   = mainRoot.findViewById(R.id.character_id);
        closeBtn        = mainRoot.findViewById(R.id.family_small_exit_btn);
        snapshotView    = mainRoot.findViewById(R.id.character_img);

        loadNickname(context);
        applyFamilyData(name, reputation, money, skinId, playerId);

        if (closeBtn != null) {
            closeBtn.setOnClickListener(v -> {
                if (isAnimating) return;
                Log.d("FAMILY_ACTION", "⬅ Закрытие FamilyAction, возврат в FamilyMenu");
                hideViewWithAnim();

                rootContainer.postDelayed(() -> Samp.getInstance().showFamilyMenu(
                        currentName, currentMoney, currentReputation
                ), 250);
            });
        }
    }

    /** 🔄 Позволяет обновить данные, не пересоздавая UI */
    public void applyFamilyData(String name, int reputation, int money, int skinId, int playerId) {
        this.currentName = name == null || name.isEmpty() ? "Без семьи" : name;
        this.currentMoney = money;
        this.currentReputation = reputation;
        this.currentSkinId = skinId;
        this.currentPlayerId = playerId;

        if (tvFamilyName != null)
            tvFamilyName.setText(currentName.toUpperCase(Locale.ROOT));

        NumberFormat nf = NumberFormat.getInstance(new Locale("ru", "RU"));
        if (tvCashAmount != null)
            tvCashAmount.setText("₽ " + nf.format(money));
        if (tvRepAmount != null)
            tvRepAmount.setText(nf.format(reputation));
        if (tvCharacterId != null)
            tvCharacterId.setText(playerId + " ID");
        if (tvCharacterName != null)
            tvCharacterName.setText(playerNickname);

        updateSnapshot();

        Log.d("FAMILY_ACTION", "📌 Обновлены данные | name=" + name +
                " | rep=" + reputation +
                " | money=" + money +
                " | skin=" + skinId +
                " | playerId=" + playerId);
    }

    /** Загружает ник из settings.ini */
    private void loadNickname(Context context) {
        try {
            File iniFile = new File(context.getExternalFilesDir(null), "SAMP/settings.ini");
            if (iniFile.exists()) {
                Wini ini = new Wini(iniFile);
                String name = ini.get("client", "name");
                if (name != null && !name.isEmpty())
                    playerNickname = name;
            }
        } catch (IOException ignored) { }
    }

    /** Рендер снапшота */
    private void updateSnapshot() {
        if (snapshotView == null) return;

        Log.d("FAMILY_ACTION", "🖼 Рендер headshot: skin=" + currentSkinId);

        try {
            Samp.setLocalPlayerSkinStatic(currentSkinId);
            Samp.updatePlayerSnapshotSilentlyStatic();
            SnapShot.setLastSnapshotTo(snapshotView);

        } catch (Throwable t) {
            Log.e("FAMILY_ACTION", "❌ Ошибка снапшота: " + t.getMessage());
            SnapShot.setLastSnapshotTo(snapshotView);
        }
    }

    /** Показывает */
    public void showView() {
        if (isVisible || isAnimating) return;

        rootContainer.post(() -> {
            mainRoot.setVisibility(View.VISIBLE);
            rootContainer.setVisibility(View.VISIBLE);

            mainRoot.setAlpha(0f);
            mainRoot.animate()
                    .alpha(1f)
                    .setDuration(250)
                    .setInterpolator(new DecelerateInterpolator())
                    .setListener(new AnimatorListenerAdapter() {
                        @Override public void onAnimationStart(Animator animation) { isAnimating = true; }
                        @Override public void onAnimationEnd(Animator animation) { isVisible = true; isAnimating = false; }
                    });
        });
    }

    /** Скрывает */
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
                            isVisible = false;
                            isAnimating = false;
                        }
                    });
        });
    }

    public View getRoot() { return rootContainer; }
}
