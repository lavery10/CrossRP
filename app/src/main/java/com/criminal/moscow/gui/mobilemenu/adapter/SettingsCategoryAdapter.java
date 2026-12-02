package com.criminal.moscow.gui.mobilemenu.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.criminal.moscow.R;
import com.criminal.moscow.gui.models.SettingsCategory;

import java.util.List;

public class SettingsCategoryAdapter extends RecyclerView.Adapter<SettingsCategoryAdapter.SettingsCategoryHolder> {
    private List<SettingsCategory> lSettingsCategoty;
    private OnUserClickListener onUserClickListener;
    public interface OnUserClickListener {
        void click(SettingsCategory dataCategory, View view);
    }

    public SettingsCategoryAdapter(List<SettingsCategory> list, SettingsCategoryAdapter.OnUserClickListener onUserClickListener) {
        this.lSettingsCategoty = list;
        this.onUserClickListener = onUserClickListener;
    }

    @Override
    public SettingsCategoryHolder onCreateViewHolder(ViewGroup viewGroup, int i) {
        return new SettingsCategoryAdapter.SettingsCategoryHolder(LayoutInflater.from(viewGroup.getContext()).inflate(R.layout.settings_category_item, viewGroup, false));
    }

    public void onBindViewHolder(SettingsCategoryHolder settingsCategoryHolder, int i) {
        SettingsCategory SettingsCategory = this.lSettingsCategoty.get(i);
        settingsCategoryHolder.nameCategoryButton.setText(SettingsCategory.getNameButton());
    }

    @Override
    public int getItemCount() {return this.lSettingsCategoty.size();}

    public class SettingsCategoryHolder extends RecyclerView.ViewHolder {
        ImageView bcgFill;
        TextView nameCategoryButton;

        public SettingsCategoryHolder(View view) {
            super(view);
            this.nameCategoryButton = (TextView) view.findViewById(R.id.settings_category_text);
            view.setOnClickListener(view2 ->
                    SettingsCategoryAdapter.this.onUserClickListener.click(SettingsCategoryAdapter.this.lSettingsCategoty.get(SettingsCategoryAdapter.SettingsCategoryHolder.this.getLayoutPosition()), view2)
            );
        }
    }
}
