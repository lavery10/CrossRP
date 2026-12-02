// Echo Cross
// Telegram: @tasjJson
package com.criminal.moscow.gui.mobilemenu;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.criminal.moscow.R;
import com.criminal.moscow.gui.mobilemenu.adapter.SettingsAdapter;
import com.criminal.moscow.gui.mobilemenu.adapter.SettingsCategoryAdapter;
import com.criminal.moscow.gui.models.SettingType;
import com.criminal.moscow.gui.models.SettingsCategory;

import java.util.ArrayList;
import java.util.Arrays;

public class SettingsMenuManager {

    public native void saveSettings();

    public interface OnCloseListener {
        void onClose();
    }

    private final Activity activity;
    private final ConstraintLayout root;
    private final OnCloseListener onClose;

    private final ArrayList<SettingsCategory> categoryList = new ArrayList<>();
    private final ArrayList<SettingType> settingsList = new ArrayList<>();

    private RecyclerView categoryRecyclerView;
    private RecyclerView settingsRecyclerView;

    public SettingsMenuManager(Activity activity, OnCloseListener onClose) {
        this.activity = activity;
        this.onClose = onClose;

        LayoutInflater inflater =
                (LayoutInflater) activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);

        root = (ConstraintLayout) inflater.inflate(
                R.layout.settings_menu_layout, null, false
        );

        ViewGroup uiRoot = activity.findViewById(R.id.ui_layout);
        uiRoot.addView(root);

        root.setVisibility(ConstraintLayout.GONE);
        root.setElevation(9000f);

        categoryRecyclerView = root.findViewById(R.id.category_rc);
        settingsRecyclerView = root.findViewById(R.id.settings_rc);

        categoryRecyclerView.setLayoutManager(new LinearLayoutManager(activity));
        settingsRecyclerView.setLayoutManager(new LinearLayoutManager(activity));

        LinearLayout backBtn = root.findViewById(R.id.back_btn);
        backBtn.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(activity, R.anim.button_click));
            saveSettings();
            hide();

            if (onClose != null) {
                onClose.onClose();
            }
        });

        setupCategories();
    }

    private void setupCategories() {
        categoryList.clear();
        categoryList.addAll(Arrays.asList(
                new SettingsCategory(0, "Персонализация"),
                new SettingsCategory(1, "Управление"),
                new SettingsCategory(2, "Графика"),
                new SettingsCategory(3, "Аудио"),
                new SettingsCategory(4, "Игра")
        ));

        categoryRecyclerView.setAdapter(
                new SettingsCategoryAdapter(categoryList, (cat, v) -> {
                    v.startAnimation(AnimationUtils.loadAnimation(activity, R.anim.button_click));
                    showSettings(cat.getId());
                })
        );
    }

    private void showSettings(int categoryId) {
        settingsList.clear();
        settingsList.addAll(getSettings(categoryId));

        settingsRecyclerView.setAdapter(
                new SettingsAdapter(
                        settingsList,
                        (setting, view) ->
                                view.startAnimation(
                                        AnimationUtils.loadAnimation(activity, R.anim.button_click)
                                )
                )
        );
    }

    private ArrayList<SettingType> getSettings(int type) {
        switch (type) {
            case 0:
                return new ArrayList<>(Arrays.asList(
                        new SettingType(3, "выбор клавиатуры", 42),
                        new SettingType(3, "аксессуары в транспорте", 41),
                        new SettingType(4, "меню транспорта", 43),
                        new SettingType(4, "голосовой чат фракции", 40),
                        new SettingType(4, "игровой чат", 39)
                ));
            case 1:
                return new ArrayList<>(Arrays.asList(
                        new SettingType(0, "настройка управления", 5),
                        new SettingType(3, "настройка сенсоров", 6),
                        new SettingType(4, "управление автомобилем", 3),
                        new SettingType(4, "акселерометр", 8),
                        new SettingType(4, "перевернуть вид", 15),
                        new SettingType(3, "кнопка голосового чата", 44)
                ));
            case 2:
                return new ArrayList<>(Arrays.asList(
                        new SettingType(1, "яркость", 16),
                        new SettingType(3, "спецэффекты", 0),
                        new SettingType(1, "разрешение экрана", 1),
                        new SettingType(1, "дальность прорисовки", 2),
                        new SettingType(2, "отражение на транспорте", 7),
                        new SettingType(3, "качество теней", 5),
                        new SettingType(4, "звёздное небо", 38)
                ));
            case 3:
                return new ArrayList<>(Arrays.asList(
                        new SettingType(1, "спецэффекты", 11),
                        new SettingType(1, "радио", 12),
                        new SettingType(4, "объёмный звук", 14)
                ));
            case 4:
                return new ArrayList<>(Arrays.asList(
                        new SettingType(4, "отображать debug", 45),
                        new SettingType(4, "высота камеры", 10),
                        new SettingType(4, "вибрация", 29),
                        new SettingType(1, "ограничение FPS", 24),
                        new SettingType(4, "GPS 3D метка", 37)
                ));
            default:
                return new ArrayList<>();
        }
    }

    public void show() {
        showSettings(0);
        root.setVisibility(ConstraintLayout.VISIBLE);
        root.bringToFront();
    }

    public void hide() {
        root.setVisibility(ConstraintLayout.GONE);
    }

    public ConstraintLayout getRoot() {
        return root;
    }
}
