package com.criminal.launcher.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup; // добавь этот импорт
import android.widget.ImageView; // добавь этот импорт

import androidx.annotation.NonNull; // добавь этот импорт
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.criminal.moscow.R;
import com.criminal.launcher.services.model.NewsNews;

import java.util.List; // добавь этот импорт

public class newAdapterNews extends RecyclerView.Adapter<newAdapterNews.ViewHolder> {

    private final Context context;
    private final List<NewsNews> list;

    public newAdapterNews(Context context, List<NewsNews> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_newss, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        NewsNews item = list.get(position);

       Glide.with(context)
                .load(item.getImageUrl())
                .into(holder.image);
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView image;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.news_img);
        }
    }
}
