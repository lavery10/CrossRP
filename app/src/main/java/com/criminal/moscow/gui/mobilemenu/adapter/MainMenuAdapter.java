// Echo Cross
// Telegram: @tasjJson
package com.criminal.moscow.gui.mobilemenu.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.criminal.moscow.R;
import com.criminal.moscow.gui.mobilemenu.model.MainMenuItem;

import java.util.List;

public class MainMenuAdapter extends RecyclerView.Adapter<MainMenuAdapter.ViewHolder> {

    private final List<MainMenuItem> items;

    public MainMenuAdapter(List<MainMenuItem> items) {
        this.items = items;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.pause_item, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        MainMenuItem item = items.get(position);

        holder.title.setText(item.getTitle());
        holder.button.setImageResource(item.getIconRes());

        // 🔥 КЛИК ТОЛЬКО ПО ИКОНКЕ
        holder.button.setOnClickListener(v -> {
            v.startAnimation(
                    AnimationUtils.loadAnimation(v.getContext(), R.anim.button_click)
            );
            item.run();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /* ================= VIEW HOLDER ================= */

    public static class ViewHolder extends RecyclerView.ViewHolder {

        ImageButton button;
        TextView title;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            button = itemView.findViewById(R.id.main_menu_btn);
            title  = itemView.findViewById(R.id.menu_item_title);
        }
    }
}
