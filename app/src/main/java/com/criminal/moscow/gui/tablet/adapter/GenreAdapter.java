package com.criminal.moscow.gui.tablet.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.criminal.moscow.R;

import java.util.List;

public class GenreAdapter extends RecyclerView.Adapter<GenreAdapter.GenreVH> {

    public interface OnGenreClickListener { void onGenreClick(String genre); }

    private final List<String> genres;
    private final OnGenreClickListener listener;

    public GenreAdapter(List<String> genres, OnGenreClickListener listener) {
        this.genres = genres;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GenreVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.tablet_music_genre_item, parent, false);
        return new GenreVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull GenreVH holder, int position) {
        String genre = genres.get(position);
        holder.genreName.setText(genre);
        holder.itemView.setOnClickListener(v -> listener.onGenreClick(genre));
    }

    @Override
    public int getItemCount() { return genres.size(); }

    static class GenreVH extends RecyclerView.ViewHolder {
        TextView genreName;
        GenreVH(View itemView) {
            super(itemView);
            genreName = itemView.findViewById(R.id.genre_name);
        }
    }
}
