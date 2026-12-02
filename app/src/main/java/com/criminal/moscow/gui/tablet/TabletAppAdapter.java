package com.criminal.moscow.gui.tablet;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.criminal.moscow.R;

public class TabletAppAdapter extends RecyclerView.Adapter<TabletAppAdapter.TabletAppViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    // 0 – Музыка, 1 – Телефон
    private final int[] iconResIds = new int[]{
            R.drawable.tablet_yamusic_icon,   // Музыка
            R.drawable.tablet_phone_icon    // Телефон
    };

    private final String[] titles = new String[]{
            "Музыка",
            "Телефон"
    };

    private final OnItemClickListener onItemClickListener;

    public TabletAppAdapter(OnItemClickListener listener) {
        this.onItemClickListener = listener;
    }

    @NonNull
    @Override
    public TabletAppViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.tablet_app_item, parent, false);
        return new TabletAppViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull TabletAppViewHolder holder, int position) {
        if (position < 0 || position >= titles.length) return;

        holder.title.setText(titles[position]);
        holder.icon.setImageResource(iconResIds[position]);

        holder.root.setOnClickListener(v -> {
            if (onItemClickListener != null) {
                onItemClickListener.onItemClick(position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return titles.length;
    }

    static class TabletAppViewHolder extends RecyclerView.ViewHolder {

        final View root;
        final ImageView icon;
        final TextView title;

        TabletAppViewHolder(@NonNull View itemView) {
            super(itemView);
            root = itemView.findViewById(R.id.tablet_app_item_root);
            icon = itemView.findViewById(R.id.app_icon);
            title = itemView.findViewById(R.id.app_title);
        }
    }
}
