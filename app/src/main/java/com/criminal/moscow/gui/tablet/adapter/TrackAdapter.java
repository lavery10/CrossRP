package com.criminal.moscow.gui.tablet.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.criminal.moscow.R;
import com.criminal.moscow.gui.tablet.model.Track;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class TrackAdapter extends RecyclerView.Adapter<TrackAdapter.TrackVH> {

    public interface OnTrackClickListener { void onTrackClick(Track track); }
    public interface OnFavouriteClickListener { void onFavouriteClick(Track track); }

    private final List<Track> tracks;
    private final OnTrackClickListener trackListener;
    private final OnFavouriteClickListener favListener;
    private final Set<String> favouriteLinks;           // для активной иконки сердечка
    private final Map<String, Integer> durationCacheMs; // link -> duration(ms)

    public TrackAdapter(List<Track> tracks,
                        OnTrackClickListener trackListener,
                        OnFavouriteClickListener favListener,
                        Set<String> favouriteLinks,
                        Map<String, Integer> durationCacheMs) {
        this.tracks = tracks;
        this.trackListener = trackListener;
        this.favListener = favListener;
        this.favouriteLinks = favouriteLinks;
        this.durationCacheMs = durationCacheMs;
    }

    @NonNull
    @Override
    public TrackVH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.tablet_music_item, parent, false);
        return new TrackVH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TrackVH h, int position) {
        Track t = tracks.get(position);
        h.trackName.setText(t.name);
        h.trackSinger.setText(t.singer);

        // реальная длительность из кэша (или тире, если ещё не подтянулась)
        Integer durMs = durationCacheMs.get(t.link);
        h.trackTime.setText(durMs != null ? formatTime(durMs) : "—:—");

        // сердечко: актив/неактив
        boolean fav = favouriteLinks.contains(t.link);
        h.favIcon.setImageResource(fav
                ? R.drawable.favourites_icon_active
                : R.drawable.tablet_music_favourites_icon);

        h.itemView.setOnClickListener(v -> trackListener.onTrackClick(t));
        h.favIcon.setOnClickListener(v -> favListener.onFavouriteClick(t));
    }

    @Override
    public int getItemCount() { return tracks.size(); }

    static class TrackVH extends RecyclerView.ViewHolder {
        TextView trackName, trackSinger, trackTime;
        ImageView favIcon;
        TrackVH(View itemView) {
            super(itemView);
            trackName = itemView.findViewById(R.id.track_name);
            trackSinger = itemView.findViewById(R.id.track_singer);
            trackTime  = itemView.findViewById(R.id.track_time);
            favIcon    = itemView.findViewById(R.id.favourites_icon);
        }
    }

    // локальный форматтер времени — чтобы не было «красного»
    private static String formatTime(int ms) {
        int totalSec = ms / 1000;
        int m = totalSec / 60;
        int s = totalSec % 60;
        return String.format("%d:%02d", m, s);
    }
}
