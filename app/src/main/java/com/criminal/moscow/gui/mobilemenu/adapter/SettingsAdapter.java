package com.criminal.moscow.gui.mobilemenu.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.recyclerview.widget.RecyclerView;

import com.criminal.moscow.R;
import com.criminal.moscow.core.Samp;
import com.criminal.moscow.gui.models.SettingType;

import java.util.ArrayList;
import java.util.List;

public class SettingsAdapter extends RecyclerView.Adapter<SettingsAdapter.SettingsViewHolder> {
    private List<SettingType> lSettings;
    private SettingsAdapter.OnUserClickListener onUserClickListener;
    public interface OnUserClickListener {
        void click(SettingType dataSettings, View view);
    }

    public native void setSetting(int id, int value);
    public native int getSetting(int id);

    String[] text_sfx_vs = {"низкие", "средние", "лучшие"};
    String[] text_car_ref = {"Выключены", "низкие", "средние", "лучшие"};
    String[] text_sky = {"стандарт", "улучшенное"};
    String[] text_shadows = {"Выключены" ,"минимальное", "лучшее"};
    String[] text_sen = {"низко", "средне", "высоко"};
    String[] text_cam = {"низко", "высоко"};
    String[] text_carcontr = {"Джойстик", "Кнопки"};
    String[] text_keyboard = {"SAMP", "GTECH", "системная"};
    String[] text_aks = {"не видны", "видны на байках", "видны всегда"};
    String[] text_vehmenu = {"по зажатию", "нажатие"};
    String[] text_ask = {"выкл", "вкл"};
    String[] text_chat = {"скрыт", "виден"};
    String[] text_voice = {"спрятана", "по зажатию", "переключая"};

    public SettingsAdapter(List<SettingType> list, SettingsAdapter.OnUserClickListener onUserClickListener) {
        this.lSettings = list;
        this.onUserClickListener = onUserClickListener;
    }

    @Override
    public SettingsViewHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new SettingsAdapter.SettingsViewHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.settings_menu_item, viewGroup, false));
    }

    public void onBindViewHolder(SettingsViewHolder holder, int i) {
        SettingType SettingType = this.lSettings.get(i);
        int setId = SettingType.getId();
        holder.view.setOnTouchListener(null);
        holder.view.setOnClickListener(null);
        holder.setting_title.setText(SettingType.getText());
        List<ImageView> checkBoxes = new ArrayList<>();

        holder.chkbx1.setTag(0);
        holder.chkbx2.setTag(1);
        holder.chkbx3.setTag(2);
        holder.chkbx4.setTag(3);

        switch (SettingType.getType()) {
            case 0: {
                holder.setting_progress.setVisibility(View.GONE);
                holder.setting_arrow.setVisibility(View.VISIBLE);
                holder.setting_arrow.setOnClickListener(View -> {
                    setSetting(SettingType.getId(), 1);
                });
                holder.seekBar.setVisibility(View.GONE);

                holder.chkbx1.setVisibility(View.GONE);
                holder.chkbx_name1.setVisibility(View.GONE);

                holder.chkbx2.setVisibility(View.GONE);
                holder.chkbx_name2.setVisibility(View.GONE);

                holder.chkbx3.setVisibility(View.GONE);
                holder.chkbx_name3.setVisibility(View.GONE);

                holder.chkbx4.setVisibility(View.GONE);
                holder.chkbx_name4.setVisibility(View.GONE);
                break;
            }
            case 1: {
                holder.setting_progress.setVisibility(View.VISIBLE);
                holder.setting_arrow.setVisibility(View.GONE);
                holder.seekBar.setVisibility(View.VISIBLE);

                holder.chkbx1.setVisibility(View.GONE);
                holder.chkbx_name1.setVisibility(View.GONE);

                holder.chkbx2.setVisibility(View.GONE);
                holder.chkbx_name2.setVisibility(View.GONE);

                holder.chkbx3.setVisibility(View.GONE);
                holder.chkbx_name3.setVisibility(View.GONE);

                holder.chkbx4.setVisibility(View.GONE);
                holder.chkbx_name4.setVisibility(View.GONE);

                holder.seekBar.setProgress(getSetting(SettingType.getId()));
                holder.seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {

                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        holder.setting_progress.setText(progress + " %");
                        setSetting(SettingType.getId(), progress);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                });
                break;
            }
            case 2: {
                holder.setting_progress.setVisibility(View.GONE);
                holder.setting_arrow.setVisibility(View.GONE);
                holder.seekBar.setVisibility(View.GONE);

                holder.chkbx1.setVisibility(View.VISIBLE);
                holder.chkbx_name1.setVisibility(View.VISIBLE);
                checkBoxes.add(holder.chkbx1);

                holder.chkbx2.setVisibility(View.VISIBLE);
                holder.chkbx_name2.setVisibility(View.VISIBLE);
                checkBoxes.add(holder.chkbx2);

                holder.chkbx3.setVisibility(View.VISIBLE);
                holder.chkbx_name3.setVisibility(View.VISIBLE);
                checkBoxes.add(holder.chkbx3);

                holder.chkbx4.setVisibility(View.VISIBLE);
                holder.chkbx_name4.setVisibility(View.VISIBLE);
                checkBoxes.add(holder.chkbx4);

                if (setId == 7)
                    setTextForCheckboxes(holder, 9);
                break;
            }
            case 3: {
                holder.setting_progress.setVisibility(View.GONE);
                holder.setting_arrow.setVisibility(View.GONE);
                holder.seekBar.setVisibility(View.GONE);

                holder.chkbx1.setVisibility(View.VISIBLE);
                holder.chkbx_name1.setVisibility(View.VISIBLE);
                checkBoxes.add(holder.chkbx1);

                holder.chkbx2.setVisibility(View.VISIBLE);
                holder.chkbx_name2.setVisibility(View.VISIBLE);
                checkBoxes.add(holder.chkbx2);

                holder.chkbx3.setVisibility(View.VISIBLE);
                holder.chkbx_name3.setVisibility(View.VISIBLE);
                checkBoxes.add(holder.chkbx3);

                holder.chkbx4.setVisibility(View.GONE);
                holder.chkbx_name4.setVisibility(View.GONE);

                if (setId == 42)
                    setTextForCheckboxes(holder, 0);
                else if (setId == 41)
                    setTextForCheckboxes(holder, 1);
                else if (setId == 6)
                    setTextForCheckboxes(holder, 5);
                else if (setId == 44)
                    setTextForCheckboxes(holder, 7);
                else if (setId == 0)
                    setTextForCheckboxes(holder, 8);
                else if (setId == 5)
                    setTextForCheckboxes(holder, 10);
                break;
            }

            case 4: {
                holder.setting_progress.setVisibility(View.GONE);
                holder.setting_arrow.setVisibility(View.GONE);
                holder.seekBar.setVisibility(View.GONE);

                holder.chkbx1.setVisibility(View.VISIBLE);
                holder.chkbx_name1.setVisibility(View.VISIBLE);
                checkBoxes.add(holder.chkbx1);

                holder.chkbx2.setVisibility(View.VISIBLE);
                holder.chkbx_name2.setVisibility(View.VISIBLE);
                checkBoxes.add(holder.chkbx2);

                holder.chkbx3.setVisibility(View.GONE);
                holder.chkbx_name3.setVisibility(View.GONE);

                holder.chkbx4.setVisibility(View.GONE);
                holder.chkbx_name4.setVisibility(View.GONE);

                if (setId == 40 || setId == 8 || setId == 15 || setId == 14 || setId == 29 || setId == 37 || setId == 45)
                    setTextForCheckboxes(holder, 2);
                else if (setId == 43)
                    setTextForCheckboxes(holder, 3);
                else if (setId == 39)
                    setTextForCheckboxes(holder, 4);
                else if (setId == 3)
                    setTextForCheckboxes(holder, 6);
                else if (setId == 38)
                    setTextForCheckboxes(holder, 11);
                else if (setId == 10)
                    setTextForCheckboxes(holder, 12);
                break;
            }
        }

        if (!checkBoxes.isEmpty()) {
            int currentSetting = getSetting(SettingType.getId());

            for (ImageView checkBox : checkBoxes) {checkBox.setImageResource(R.drawable.settings_menu_checkbox_inactive);}
            if (currentSetting >= 0 && currentSetting < checkBoxes.size()) {checkBoxes.get(currentSetting).setImageResource(R.drawable.settings_menu_checkbox_active);}

            for (ImageView checkBox : checkBoxes) {
                checkBox.setOnClickListener(v -> {
                    for (ImageView otherCheckBox : checkBoxes) {
                        otherCheckBox.setImageResource(R.drawable.settings_menu_checkbox_inactive);
                    }
                    checkBox.setImageResource(R.drawable.settings_menu_checkbox_active);
                    int checkBoxNumber = (int) checkBox.getTag();
                    setSetting(SettingType.getId(), checkBoxNumber);
                });
            }
        }
    }

    private void updateCheckboxImage(ImageView checkbox, boolean isOn) {
        if (isOn) {
            checkbox.setImageResource(R.drawable.settings_menu_checkbox_active);
        } else {
            checkbox.setImageResource(R.drawable.settings_menu_checkbox_inactive);
        }
    }

    public void setTextForCheckboxes(SettingsViewHolder holder, int type){
        switch (type) {
            case 0:
                holder.chkbx_name1.setText(text_keyboard[0]);
                holder.chkbx_name2.setText(text_keyboard[1]);
                holder.chkbx_name3.setText(text_keyboard[2]);
                break;
            case 1:
                holder.chkbx_name1.setText(text_aks[0]);
                holder.chkbx_name2.setText(text_aks[1]);
                holder.chkbx_name3.setText(text_aks[2]);
                break;
            case 2:
                holder.chkbx_name1.setText(text_ask[0]);
                holder.chkbx_name2.setText(text_ask[1]);
                break;
            case 3:
                holder.chkbx_name1.setText(text_vehmenu[0]);
                holder.chkbx_name2.setText(text_vehmenu[1]);
                break;
            case 4:
                holder.chkbx_name1.setText(text_chat[0]);
                holder.chkbx_name2.setText(text_chat[1]);
                break;
            case 5:
                holder.chkbx_name1.setText(text_sen[0]);
                holder.chkbx_name2.setText(text_sen[1]);
                holder.chkbx_name3.setText(text_sen[2]);
                break;
            case 6:
                holder.chkbx_name1.setText(text_carcontr[0]);
                holder.chkbx_name2.setText(text_carcontr[1]);
                break;
            case 7:
                holder.chkbx_name1.setText(text_voice[0]);
                holder.chkbx_name2.setText(text_voice[1]);
                holder.chkbx_name3.setText(text_voice[2]);
                break;
            case 8:
                holder.chkbx_name1.setText(text_sfx_vs[0]);
                holder.chkbx_name2.setText(text_sfx_vs[1]);
                holder.chkbx_name3.setText(text_sfx_vs[2]);
                break;
            case 9:
                holder.chkbx_name1.setText(text_car_ref[0]);
                holder.chkbx_name2.setText(text_car_ref[1]);
                holder.chkbx_name3.setText(text_car_ref[2]);
                holder.chkbx_name4.setText(text_car_ref[3]);
                break;
            case 10:
                holder.chkbx_name1.setText(text_shadows[0]);
                holder.chkbx_name2.setText(text_shadows[1]);
                holder.chkbx_name3.setText(text_shadows[2]);
                break;
            case 11:
                holder.chkbx_name1.setText(text_sky[0]);
                holder.chkbx_name2.setText(text_sky[1]);
                break;
            case 12:
                holder.chkbx_name1.setText(text_cam[0]);
                holder.chkbx_name2.setText(text_cam[1]);
                break;
        }
    }

    @Override
    public int getItemCount() {return this.lSettings.size();}

    public class SettingsViewHolder extends RecyclerView.ViewHolder {
        View view;
        AppCompatSeekBar seekBar;
        TextView setting_title;
        TextView setting_progress;
        ImageView setting_arrow;

        ImageView chkbx1;
        TextView chkbx_name1;

        ImageView chkbx2;
        TextView chkbx_name2;

        ImageView chkbx3;
        TextView chkbx_name3;

        ImageView chkbx4;
        TextView chkbx_name4;

        public SettingsViewHolder(View view) {
            super(view);
            this.view = view;
            setting_arrow = view.findViewById(R.id.settings_menu_arrow);
            seekBar = view.findViewById(R.id.settings_menu_seek_bar);
            setting_title = view.findViewById(R.id.settings_menu_title);
            setting_progress  = view.findViewById(R.id.settings_menu_progress);

            //крч ебучие чекбоксы
            chkbx1 = view.findViewById(R.id.settings_menu_checkbox_first);
            chkbx_name1 = view.findViewById(R.id.settings_menu_label_first);

            chkbx2 = view.findViewById(R.id.settings_menu_checkbox_second);
            chkbx_name2 = view.findViewById(R.id.settings_menu_label_second);

            chkbx3 = view.findViewById(R.id.settings_menu_checkbox_third);
            chkbx_name3 = view.findViewById(R.id.settings_menu_label_third);

            chkbx4 = view.findViewById(R.id.settings_menu_checkbox_four);
            chkbx_name4 = view.findViewById(R.id.settings_menu_label_four);
        }
    }
}
