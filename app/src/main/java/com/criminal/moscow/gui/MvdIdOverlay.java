package com.criminal.moscow.gui;

import android.app.Activity;
import android.graphics.Bitmap;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.criminal.moscow.R;

public class MvdIdOverlay {

    public static final String AUTHOR = "Echo Cross";
    private static final String TAG   = "MvdIdOverlay";

    private final Activity activity;
    private ConstraintLayout root, container;
    private ImageView ivSkin;
    private TextView tvFio, tvFraction, tvJobTitle, tvIdTitle, tvPermission;

    private final AccelerateDecelerateInterpolator ease = new AccelerateDecelerateInterpolator();
    private static final long ANIM_IN = 150L, ANIM_OUT = 120L, ANIM_PRESS = 80L;
    private boolean isAnimating = false;

    public MvdIdOverlay(Activity activity){
        this.activity = activity;
        bind();
        wireClose();
        hide();
        safeInit(); // JNI: сохранит GlobalRef на этот объект
    }

    /* ===== JNI glue ===== */
    private native void init();
    private void safeInit(){ try { init(); } catch (Throwable ignore) {} }

    /* ===== View binding ===== */
    private void bind(){
        root = activity.findViewById(R.id.mvd_id);
        if (root == null) {
            Log.e(TAG, "bind(): root mvd_id is null. Убедись, что layout удостоверения добавлен в текущий UI.");
            return;
        }
        container   = root.findViewById(R.id.mvd_id_container);
        ivSkin      = root.findViewById(R.id.skins_image);
        tvFio       = root.findViewById(R.id.fio);
        tvFraction  = root.findViewById(R.id.mvd_rus_title);
        tvJobTitle  = root.findViewById(R.id.job_title);
        tvIdTitle   = root.findViewById(R.id.id_title);
        tvPermission= root.findViewById(R.id.permission_title);

        root.setClickable(true);
        root.setFocusable(true);
    }

    private void wireClose(){
        if (root == null) return;
        final View close = root.findViewById(R.id.close_mvd_id);
        if (close == null) return;

        close.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(ANIM_PRESS).setInterpolator(ease).start();
            } else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(ANIM_PRESS).setInterpolator(ease).start();
            }
            return false;
        });

        close.setOnClickListener(v -> hideAnimated());
    }

    /* ===== Visibility ===== */
    public void show(){
        activity.runOnUiThread(() -> {
            if (root == null || container == null) { bind(); if (root == null || container == null) return; }

            View parent = (View) root.getParent();
            if (parent != null) parent.bringToFront();

            if (root.getVisibility() != View.VISIBLE) {
                root.setAlpha(1f);
                root.setVisibility(View.VISIBLE);
                root.bringToFront();

                container.setAlpha(0f);
                container.setScaleX(0.98f);
                container.setScaleY(0.98f);
                isAnimating = true;
                container.animate()
                        .alpha(1f).scaleX(1f).scaleY(1f)
                        .setDuration(ANIM_IN).setInterpolator(ease)
                        .withEndAction(() -> isAnimating = false)
                        .start();
            } else {
                root.bringToFront();
            }
        });
    }

    public void hide(){
        activity.runOnUiThread(() -> {
            if (root != null) root.setVisibility(View.GONE);
            if (container != null) {
                container.setAlpha(1f);
                container.setScaleX(1f);
                container.setScaleY(1f);
            }
            isAnimating = false;
        });
    }

    private void hideAnimated(){
        activity.runOnUiThread(() -> {
            if (root == null || container == null) return;
            if (root.getVisibility() != View.VISIBLE || isAnimating) { hide(); return; }
            isAnimating = true;
            container.animate()
                    .alpha(0f).scaleX(0.96f).scaleY(0.96f)
                    .setDuration(ANIM_OUT).setInterpolator(ease)
                    .withEndAction(() -> {
                        if (root != null) root.setVisibility(View.GONE);
                        container.setAlpha(1f);
                        container.setScaleX(1f);
                        container.setScaleY(1f);
                        isAnimating = false;
                    }).start();
        });
    }

    /* ===== Data fill =====
       Протокол: прилетает rankText "Фракция • Название ранга".
       mvd_rus_title  <- фракция (по центру под гербом в XML)
       job_title      <- название ранга (должность)
       id_title       <- динамический заголовок по фракции
       permission     <- динамичный текст в зависимости от фракции
    */
    public void updateId(String nicknameOneLine, String rankText){
        activity.runOnUiThread(() -> {
            if (tvFio == null || tvFraction == null || tvJobTitle == null || tvIdTitle == null || tvPermission == null) {
                bind();
            }
            if (tvFio != null) tvFio.setText(safe(nicknameOneLine));

            String fraction = null, job = null;
            if (rankText != null) {
                String[] parts = rankText.split(" • ", 2);
                if (parts.length == 2) {
                    fraction = parts[0];
                    job      = parts[1];
                } else {
                    job = rankText;
                }
            }

            if (tvFraction != null && fraction != null && !fraction.isEmpty())
                tvFraction.setText(fraction);

            if (tvJobTitle != null && job != null)
                tvJobTitle.setText(job);

            if (tvIdTitle != null) {
                String title = buildUniversalIdTitle(fraction);
                tvIdTitle.setText(title);
            }

            if (tvPermission != null) {
                String perm = buildPermissionText(fraction);
                tvPermission.setText(perm);
            }
        });
    }

    // Универсальный заголовок для разных гос.фракций (без "№")
    private String buildUniversalIdTitle(String fractionNameRaw) {
        String f = fractionNameRaw == null ? "" : fractionNameRaw.trim();
        String ff = f.toLowerCase();

        if (ff.equals("мвд"))                 return "СЛУЖЕБНОЕ УДОСТОВЕРЕНИЕ МВД";
        if (ff.equals("фсб"))                 return "СЛУЖЕБНОЕ УДОСТОВЕРЕНИЕ ФСБ";
        if (ff.equals("россия 24"))           return "СЛУЖЕБНОЕ УДОСТОВЕРЕНИЕ СМИ";
        if (ff.equals("сухопутные войска") ||
                ff.equals("армия") ||
                ff.contains("воиск") || ff.contains("войск"))
            return "СЛУЖЕБНОЕ УДОСТОВЕРЕНИЕ ВС";

        if (ff.equals("мэрия") || ff.contains("администрац"))
            return "СЛУЖЕБНОЕ УДОСТОВЕРЕНИЕ АДМИНИСТРАЦИИ";

        if (ff.equals("больница") || ff.contains("больниц") || ff.contains("минздрав"))
            return "СЛУЖЕБНОЕ УДОСТОВЕРЕНИЕ МИНЗДРАВА";

        return "СЛУЖЕБНОЕ УДОСТОВЕРЕНИЕ";
    }

    // Динамический текст-разрешение
    private String buildPermissionText(String fractionRaw) {
        if (fractionRaw == null) return "Владелец удостоверения имеет право осуществлять служебные обязанности";
        String f = fractionRaw.toLowerCase();

        // Мэрия / Минздрав — мягкая формулировка
        if (f.equals("мэрия") || f.contains("администрац") ||
                f.equals("больница") || f.contains("больниц") || f.contains("минздрав")) {
            return "Владелец удостоверения имеет право представлять интересы организации\nи пользоваться служебными полномочиями";
        }

        // Силовые структуры — оружие/спецсредства
        if (f.equals("мвд") || f.equals("фсб") ||
                f.equals("россия 24") || // можно оставить общий текст или при желании ослабить
                f.equals("сухопутные войска") || f.equals("армия") || f.contains("войск")) {
            return "Владелец удостоверения имеет право применять огнестрельное оружие\nи специальные средства";
        }

        // Дефолт
        return "Владелец удостоверения имеет право осуществлять служебные обязанности";
    }

    /* ===== Skin snapshot ===== */
    public void setSkinBitmap(Bitmap bmp){
        activity.runOnUiThread(() -> {
            if (ivSkin == null) { bind(); }
            if (ivSkin != null && bmp != null) {
                ivSkin.setImageBitmap(bmp);
                if (ivSkin.getAlpha() < 1f) {
                    ivSkin.animate().alpha(1f).setDuration(120L).start();
                }
            }
        });
    }

    public void renderSkin(int skinId){
        activity.runOnUiThread(() -> {
            if (ivSkin == null) { bind(); }
            if (ivSkin == null) { Log.e(TAG, "renderSkin(): ivSkin is null after bind()"); return; }
            try{
                ivSkin.setVisibility(View.VISIBLE);
                ivSkin.setAlpha(0f);
                ivSkin.setScaleType(ImageView.ScaleType.CENTER_CROP);

                // Точно как в паспорте (идеальный ракурс и ориентация)
                com.criminal.moscow.SnapShot.enqueuePassportHeadshot(ivSkin, skinId);
            }catch(Throwable t){
                Log.e(TAG, "renderSkin(): exception", t);
                ivSkin.setImageResource(R.drawable.user1);
                ivSkin.animate().alpha(1f).setDuration(150L).start();
            }
        });
    }

    /* ===== Utils ===== */
    private static String safe(String s){ return (s==null || s.isEmpty()) ? "-" : s; }
}
