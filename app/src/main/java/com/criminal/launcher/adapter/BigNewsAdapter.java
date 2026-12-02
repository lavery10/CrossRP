package com.criminal.launcher.adapter;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.criminal.launcher.services.model.BigNews;
import com.criminal.moscow.R;
import java.util.List;
public class BigNewsAdapter extends RecyclerView.Adapter<BigNewsAdapter.NewsViewHolder> {

    private final Context context;
    private final List<BigNews> newsList;

    public BigNewsAdapter(Context context, List<BigNews> newsList) {
        this.context = context;
        this.newsList = newsList;
    }

    @NonNull
    @Override
    public NewsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_bignews, parent, false);
        return new NewsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewsViewHolder holder, int position) {
        BigNews news = newsList.get(position);

        holder.title.setText(news.getTitle());
        holder.date.setText(news.getDate());

        Glide.with(context)
                .load(news.getImage())
                .placeholder(R.drawable.news1) // заглушка
                .into(holder.image);
    }

    @Override
    public int getItemCount() {
        return newsList.size();
    }

    static class NewsViewHolder extends RecyclerView.ViewHolder {
        ImageView image;
        TextView title, date;

        public NewsViewHolder(@NonNull View itemView) {
            super(itemView);
            image = itemView.findViewById(R.id.image);
            title = itemView.findViewById(R.id.title);
            date = itemView.findViewById(R.id.data);
        }
    }
}
