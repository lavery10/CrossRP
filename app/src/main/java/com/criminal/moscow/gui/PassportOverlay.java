package com.criminal.moscow.gui;

import android.app.Activity;
import android.graphics.Bitmap;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.criminal.moscow.R;
import com.criminal.moscow.SnapShot;

public class PassportOverlay {

    private final Activity activity;

    private ConstraintLayout root;
    private ConstraintLayout passportContainer;

    private TextView tvSerial;
    private ImageView ivSkin;

    private TextView tvSurname, tvName;
    private TextView tvYearsCount, tvSex, tvMilitaryId, tvIssueDate;
    private TextView tvFraction, tvLaw;

    private volatile boolean isKeyboardOpen = false;
    private boolean wasVisibleBeforeKb = false;

    // анимации
    private final AccelerateDecelerateInterpolator ease = new AccelerateDecelerateInterpolator();
    private static final long ANIM_IN = 150L;
    private static final long ANIM_OUT = 120L;
    private static final long ANIM_PRESS = 80L;
    private boolean isAnimating = false;

    public PassportOverlay(Activity activity) {
        this.activity = activity;
        bindViews();
        wireCloseButton();   // обработчик + “прожим”
        hide();              // стартуем скрытыми
        safeInit();          // JNI (мягко, без падений, если не подключено)
    }

    // нативка опциональна; если её нет — safeInit() проглотит ошибку
    private native void init();

    private void safeInit() {
        try { init(); } catch (Throwable ignore) {}
    }

    private void bindViews() {
        root = activity.findViewById(R.id.passport);
        passportContainer = activity.findViewById(R.id.passport_container);

        tvSerial     = activity.findViewById(R.id.serial_number);
        ivSkin       = activity.findViewById(R.id.skin_image);

        tvSurname    = activity.findViewById(R.id.surname);
        tvName       = activity.findViewById(R.id.name);

        tvYearsCount = activity.findViewById(R.id.years_count);
        tvSex        = activity.findViewById(R.id.sex);
        tvMilitaryId = activity.findViewById(R.id.military_id);
        tvIssueDate  = activity.findViewById(R.id.issue_date);

        // убедись, что эти id есть в разметке (мы их добавляли ранее)
        tvFraction   = activity.findViewById(R.id.fraction_value);
        tvLaw        = activity.findViewById(R.id.law_value);

        // чтобы клики “не проходили” сквозь оверлей
        if (root != null) {
            root.setClickable(true);
            root.setFocusable(true);
        }
    }

    private void wireCloseButton() {
        final View close = activity.findViewById(R.id.close_passport);
        if (close == null) return;

        // лёгкая анимация нажатия
        close.setOnTouchListener((v, e) -> {
            switch (e.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate()
                            .scaleX(0.96f).scaleY(0.96f)
                            .setDuration(ANIM_PRESS)
                            .setInterpolator(ease)
                            .start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate()
                            .scaleX(1f).scaleY(1f)
                            .setDuration(ANIM_PRESS)
                            .setInterpolator(ease)
                            .start();
                    break;
            }
            return false; // даём событию дойти до onClick
        });

        // закрыть с плавной анимацией
        close.setOnClickListener(v -> hideAnimated());
    }

    public void show() {
        activity.runOnUiThread(() -> {
            if (root == null || passportContainer == null) return;
            if (isKeyboardOpen) {
                wasVisibleBeforeKb = true;
                root.setVisibility(View.GONE);
                return;
            }

            if (root.getVisibility() != View.VISIBLE) {
                root.setAlpha(1f);
                root.setVisibility(View.VISIBLE);
                root.bringToFront();

                // появление контейнера
                passportContainer.setAlpha(0f);
                passportContainer.setScaleX(0.98f);
                passportContainer.setScaleY(0.98f);
                isAnimating = true;
                passportContainer.animate()
                        .alpha(1f)
                        .scaleX(1f).scaleY(1f)
                        .setDuration(ANIM_IN)
                        .setInterpolator(ease)
                        .withEndAction(() -> isAnimating = false)
                        .start();
            } else {
                root.bringToFront();
            }
        });
    }

    public void hide() {
        activity.runOnUiThread(() -> {
            if (root != null) root.setVisibility(View.GONE);
            if (passportContainer != null) {
                passportContainer.setAlpha(1f);
                passportContainer.setScaleX(1f);
                passportContainer.setScaleY(1f);
            }
            wasVisibleBeforeKb = false;
            isAnimating = false;
        });
    }

    private void hideAnimated() {
        activity.runOnUiThread(() -> {
            if (root == null || passportContainer == null) return;
            if (root.getVisibility() != View.VISIBLE || isAnimating) {
                // если уже скрыты или в анимации — просто завершим
                hide();
                return;
            }
            isAnimating = true;
            passportContainer.animate()
                    .alpha(0f)
                    .scaleX(0.96f).scaleY(0.96f)
                    .setDuration(ANIM_OUT)
                    .setInterpolator(ease)
                    .withEndAction(() -> {
                        if (root != null) root.setVisibility(View.GONE);
                        // вернуть значения для следующего показа
                        passportContainer.setAlpha(1f);
                        passportContainer.setScaleX(1f);
                        passportContainer.setScaleY(1f);
                        wasVisibleBeforeKb = false;
                        isAnimating = false;
                    })
                    .start();
        });
    }

    public void onKeyboardVisibilityChanged(boolean open) {
        activity.runOnUiThread(() -> {
            isKeyboardOpen = open;
            if (open) {
                wasVisibleBeforeKb = (root != null && root.getVisibility() == View.VISIBLE);
                if (wasVisibleBeforeKb) root.setVisibility(View.GONE);
            } else {
                if (wasVisibleBeforeKb) {
                    show(); // вернём с анимацией
                }
                wasVisibleBeforeKb = false;
            }
        });
    }

    /**
     * обновление данных из C++/сервера
     */
    public void updatePassport(String surname,
                               String name,
                               int lawAbidance,
                               String militaryTicket,
                               String fraction,
                               int yearsInRegion,
                               String sex,
                               String issueDate,
                               String serialNumber) {

        activity.runOnUiThread(() -> {
            setTextSafe(tvSerial, serialNumber);
            setTextSafe(tvSurname, surname);
            setTextSafe(tvName, name);
            setTextSafe(tvYearsCount, String.valueOf(yearsInRegion));
            setTextSafe(tvSex, sex);
            setTextSafe(tvMilitaryId, militaryTicket);
            setTextSafe(tvIssueDate, issueDate);
            setTextSafe(tvFraction, fraction);
            setTextSafe(tvLaw, String.valueOf(lawAbidance));
        });
    }

    public void setSkinBitmap(Bitmap bmp) {
        activity.runOnUiThread(() -> {
            if (ivSkin != null && bmp != null) ivSkin.setImageBitmap(bmp);
        });
    }

    private void setTextSafe(TextView tv, String s) {
        if (tv == null) return;
        tv.setText((s == null || s.isEmpty()) ? "-" : s);
    }

    /**
     * Рендер фото/скина игрока в паспорт.
     * Просто передай сюда skinId (модель педа).
     * Внутри — очереди рендера + плавное проявление картинки.
     */
    public void renderSkin(int skinId) {
        activity.runOnUiThread(() -> {
            if (ivSkin == null) return;
            try {
                ivSkin.setAlpha(0f); // анимация появится в setToImageView

                // Просим SnapShot постобработкой отзеркалить кадр по вертикали
                SnapShot.markNeedsFlip(ivSkin);

                // zoom, dist, yaw, pitch, offX, offY, offZ
                SnapShot.enqueuePed(
                        ivSkin,
                        skinId,
                        0.90f,   // zoom (крупный план)
                        2.0f,    // distance
                        1.0f,    // yaw
                        -10.0f,  // pitch
                        0.0f,    // offX
                        0.0f,    // offY (НЕ вертикаль)
                        -0.80f   // offZ  (вертикаль вниз)
                );
            } catch (Throwable ignored) {}
        });
    }
}
