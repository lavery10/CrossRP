//////////////////////////////////////
/// Created by viski on 29.09.2025////
//////////////////////////////////////

package com.criminal.moscow.gui.tablet;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioAttributes;
import android.media.MediaMetadataRetriever;
import android.media.MediaPlayer;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.criminal.moscow.R;
import com.criminal.moscow.gui.tablet.adapter.GenreAdapter;
import com.criminal.moscow.gui.tablet.adapter.TrackAdapter;
import com.criminal.moscow.gui.tablet.model.Track;
import com.criminal.moscow.gui.tablet.widget.EqualizerView;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.HttpURLConnection;
import java.net.URL;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;

public class TabletMusicUI {

    private static final String TAG = "TabletUI";

    private Activity activity;
    private ConstraintLayout root;
    private boolean attached = false;
    private boolean visible  = false;

    // UI
    private RecyclerView genresRc, playlistRc;
    private View playlistBg;
    private TextView favouritesTitle;

    private TextView tvTime;
    private ImageView ivBattery;

    private TextView currentTrackName, currentSinger, startTimelineCount, endTimelineCount;
    private ImageView playPauseButtonIc, nextTrackButton, previousTrackButton;
    private View playPauseButtonContainer;
    private SeekBar timelineProgress;

    private View lottieWaves;
    private EqualizerView eqView;

    private View categoryBtn, favouritesBtn, searchBtn;
    private View isCategoryActive, isFavouritesActive, isSearchActive;

    private View playTypeButton, chooseModeContainer;
    private ImageView playTypeIcon, chooseModeExitButton;
    private View headphoneButton, subwooferButton, boomboxButton;

    private ConstraintLayout searchBar;
    private EditText searchInput;
    private ImageView searchClear;

    // Данные
    private final List<Track> tracks = new ArrayList<>();
    private final Set<String> genres = new LinkedHashSet<>();
    private final List<Track> favouriteTracks = new ArrayList<>();
    private final Set<String> favouriteLinks = new LinkedHashSet<>();
    private final Deque<Track> recentTracks = new ArrayDeque<>();
    private static final int RECENT_LIMIT = 30;

    private final Map<String, Integer> durationCacheMs = new LinkedHashMap<>();
    private final ExecutorService metaExec = Executors.newFixedThreadPool(2);

    private List<Track> currentPlaylist = new ArrayList<>();
    private int currentIndex = -1;

    private MediaPlayer player;
    private boolean isPlaying = false;
    private final Handler handler = new Handler(Looper.getMainLooper());

    private enum Tab { GENRES, FAVOURITES, SEARCH }
    private enum Mode { HEADPHONES, BOOMBOX, SUBWOOFER }
    private Mode mode = Mode.HEADPHONES;

    private TrackAdapter currentTrackAdapter;

    // Часы/батарея
    private final BroadcastReceiver timeReceiver = new BroadcastReceiver() {
        @Override public void onReceive(android.content.Context context, Intent intent) {
            updateTimeNow();
        }
    };
    private final BroadcastReceiver batteryReceiver = new BroadcastReceiver() {
        @Override public void onReceive(android.content.Context context, Intent intent) {
            updateBatteryFrom(intent);
        }
    };
    private boolean receiversRegistered = false;

    private String readNickFromIni() {
        try {
            File iniFile = new File("/storage/emulated/0/Android/data/com.criminal.moscow/files/SAMP/settings.ini");
            if (iniFile.exists()) {
                BufferedReader reader = new BufferedReader(new FileReader(iniFile));
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.startsWith("name")) {
                        String[] parts = line.split("=");
                        if (parts.length == 2) { reader.close(); return parts[1].trim(); }
                    }
                }
                reader.close();
            }
        } catch (Exception ignored) {}
        return "Unknown";
    }

    public TabletMusicUI(Activity activity) {
        this.activity = activity;
        buildView();
        attachOnce();      // прикрепляем один раз
        setVisible(false); // стартово скрыт
        loadMusicJson();
    }

    private void buildView() {
        root = (ConstraintLayout) LayoutInflater.from(activity).inflate(R.layout.tablet_music, null);

        root.setClickable(true);
        root.setFocusable(true);
        root.setFocusableInTouchMode(true);

        // ---- findViewById / setup ----
        genresRc   = root.findViewById(R.id.genres_rc);
        playlistRc = root.findViewById(R.id.playlist_rc);
        playlistBg = root.findViewById(R.id.playlist_background);
        genresRc.setLayoutManager(new GridLayoutManager(activity, 2));
        playlistRc.setLayoutManager(new LinearLayoutManager(activity));

        favouritesTitle = root.findViewById(R.id.favourites_title);

        tvTime    = root.findViewById(R.id.tv_time);
        ivBattery = root.findViewById(R.id.iv_battery);

        currentTrackName         = root.findViewById(R.id.current_track_name);
        currentSinger            = root.findViewById(R.id.current_singer);
        startTimelineCount       = root.findViewById(R.id.start_timeline_count);
        endTimelineCount         = root.findViewById(R.id.end_timeline_count);
        playPauseButtonIc        = root.findViewById(R.id.play_pause_button_ic);
        playPauseButtonContainer = root.findViewById(R.id.play_pause_button);
        nextTrackButton          = root.findViewById(R.id.next_track_button);
        previousTrackButton      = root.findViewById(R.id.previous_track_button);
        timelineProgress         = root.findViewById(R.id.timeline_progress);

        View exit = root.findViewById(R.id.exit_button);
        if (exit != null) setClickWithEffect(exit, this::hide, Effect.PULSE);

        lottieWaves = root.findViewById(R.id.waves);
        if (lottieWaves != null) lottieWaves.setVisibility(View.GONE);

        eqView = new EqualizerView(activity);
        eqView.setId(View.generateViewId());
        root.addView(eqView);
        ConstraintLayout.LayoutParams lpEq = new ConstraintLayout.LayoutParams(0, dp(16));
        lpEq.startToStart = R.id.current_track_image;
        lpEq.endToEnd = R.id.current_track_image;
        lpEq.bottomToBottom = R.id.current_track_image;
        lpEq.bottomMargin = dp(6);
        eqView.setLayoutParams(lpEq);
        eqView.setVisibility(View.INVISIBLE);

        setClickWithEffect(playPauseButtonContainer, this::togglePlayPause, Effect.PULSE);
        setClickWithEffect(nextTrackButton, this::playNext, Effect.NUDGE_RIGHT);
        setClickWithEffect(previousTrackButton, this::playPrevious, Effect.NUDGE_LEFT);

        timelineProgress.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser && player != null) {
                    int pos = (player.getDuration() * progress) / 100;
                    try { player.seekTo(pos); } catch (Exception ignored) {}
                    updateStartTime(pos);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        categoryBtn        = root.findViewById(R.id.category_background);
        favouritesBtn      = root.findViewById(R.id.favourites_background);
        searchBtn          = root.findViewById(R.id.search_background);
        isCategoryActive   = root.findViewById(R.id.is_category_active);
        isFavouritesActive = root.findViewById(R.id.is_favourites_active);
        isSearchActive     = root.findViewById(R.id.is_search_active);

        if (searchBtn.getVisibility() != View.VISIBLE) searchBtn.setVisibility(View.VISIBLE);
        setClickWithEffect(categoryBtn,   this::showGenresList, Effect.PULSE);
        setClickWithEffect(favouritesBtn, this::showFavourites, Effect.PULSE);
        setClickWithEffect(searchBtn,     this::openSearchUI,   Effect.PULSE);

        playTypeButton       = root.findViewById(R.id.play_type_button);
        playTypeIcon         = root.findViewById(R.id.play_type_icon);
        chooseModeContainer  = root.findViewById(R.id.choose_mode_container);
        chooseModeExitButton = root.findViewById(R.id.choose_mode_exit_button);
        headphoneButton      = root.findViewById(R.id.headphone_button);
        subwooferButton      = root.findViewById(R.id.subwoofer_button);
        boomboxButton        = root.findViewById(R.id.boombox_button);

        chooseModeContainer.setVisibility(View.GONE);
        setClickWithEffect(playTypeButton, () -> toggleModePopup(true), Effect.PULSE);
        setClickWithEffect(playTypeIcon,   () -> toggleModePopup(true), Effect.PULSE);
        setClickWithEffect(chooseModeExitButton, () -> toggleModePopup(false), Effect.PULSE);
        setClickWithEffect(headphoneButton, () -> selectMode(Mode.HEADPHONES), Effect.PULSE);
        setClickWithEffect(boomboxButton,   () -> selectMode(Mode.BOOMBOX),    Effect.PULSE);
        setClickWithEffect(subwooferButton, () -> selectMode(Mode.SUBWOOFER),  Effect.PULSE);

        buildSearchBar();
        setSearchBarVisible(false);

        setActiveTab(Tab.GENRES);
        applyModeVisual();
    }

    /** Крепим root в android.R.id.content ОДИН раз. */
    private void attachOnce() {
        if (attached) return;
        ViewGroup content = activity.findViewById(android.R.id.content);
        if (content == null) throw new IllegalStateException("content root not found");
        // если по какой-то причине root уже где-то висит — снимем
        ViewParent p = root.getParent();
        if (p instanceof ViewGroup) ((ViewGroup) p).removeView(root);

        content.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        attached = true;
        Log.d(TAG, "attachOnce(): attached to content");
    }

    /** Пере-привязка к новой активити (напр. ребилд). */
    public void rebindActivity(Activity newActivity) {
        if (newActivity == null || newActivity == this.activity) return;
        boolean wasVisible = visible;

        // Снимем из старого content, но объект не уничтожаем
        try {
            ViewParent p = root.getParent();
            if (p instanceof ViewGroup) ((ViewGroup) p).removeView(root);
        } catch (Exception ignored) {}

        this.activity = newActivity;
        // прикрепим в новый content
        attached = false;
        attachOnce();

        setVisible(wasVisible);
        if (wasVisible) {
            registerTimeAndBattery();
            updateTimeNow();
            bringToFront();
        } else {
            unregisterTimeAndBattery();
        }
    }

    public View getRoot() { return root; }

    public boolean isAttached() { return attached && root.getParent() != null; }

    public boolean isVisible() { return visible && root.getVisibility() == View.VISIBLE && root.isShown(); }

    public void show() {
        attachOnce();      // на всякий случай
        setVisible(true);  // только VISIBLE, без remove/add
        // если играло — вернуть анимацию и иконку
        if (player != null) {
            if (isPlaying) {
                startEq();
                if (playPauseButtonIc != null)
                    playPauseButtonIc.setImageResource(R.drawable.tablet_music_stop_ic);
            } else {
                if (playPauseButtonIc != null)
                    playPauseButtonIc.setImageResource(R.drawable.launcher_play_icon);
            }
        }
        registerTimeAndBattery();
        updateTimeNow();
        bringToFront();
        Log.d(TAG, "show(): visible");
    }

    public void hide() {
        // НЕ отцепляем, только прячем
        setVisible(false);
        // НЕ останавливаем плеер — он продолжает играть в фоне
        // Только выключим анимацию эквалайзера, чтобы не крутить в скрытом UI
        if (player != null && isPlaying) {
            pauseEq();
        }
        unregisterTimeAndBattery();
        Log.d(TAG, "hide(): gone (player keeps playing)");
    }

    public void destroy() {
        // Полное удаление (если нужно при выходе из игры)
        try {
            unregisterTimeAndBattery();
        } catch (Exception ignored) {}
        try {
            stopPlayer(); // тут уже освобождаем ресурсы
        } catch (Exception ignored) {}
        try {
            ViewParent p = root.getParent();
            if (p instanceof ViewGroup) ((ViewGroup) p).removeView(root);
        } catch (Exception ignored) {}
        attached = false;
        visible  = false;
        Log.d(TAG, "destroy(): removed from content");
        //GameTabletMusic.nativeStopBoombox();
    }

    private void setVisible(boolean v) {
        this.visible = v;
        root.setVisibility(v ? View.VISIBLE : View.GONE);
    }

    private void bringToFront() {
        try {
            root.bringToFront();
            root.setElevation(10000f);
            root.setTranslationZ(10000f);
            root.requestLayout();
            root.invalidate();
        } catch (Exception ignored) {}
    }

    // ===== JSON =====
    private void loadMusicJson() {
        new Thread(() -> {
            try {
                URL url = new URL("http://wh27264.web2.maze-tech.ru/music.json");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setConnectTimeout(7000);
                conn.setReadTimeout(10000);
                InputStream is = conn.getInputStream();
                InputStreamReader reader = new InputStreamReader(is);

                JsonParser parser = new JsonParser();
                JsonObject root = parser.parse(reader).getAsJsonObject();
                JsonArray jsonTracks = root.getAsJsonArray("tracks");
                Gson gson = new Gson();

                tracks.clear();
                genres.clear();
                for (JsonElement el : jsonTracks) {
                    Track t = gson.fromJson(el, Track.class);
                    tracks.add(t);
                    if (t.genre != null) genres.add(t.genre);
                }

                handler.post(this::showGenresList);

            } catch (Exception e) {
                handler.post(() -> Toast.makeText(activity,
                        "Ошибка загрузки музыки", Toast.LENGTH_SHORT).show());
            }
        }).start();
    }

    // ===== Экраны =====
    private void showGenresList() {
        setActiveTab(Tab.GENRES);
        favouritesTitle.setText("Жанры");
        setSearchBarVisible(false);

        genresRc.setVisibility(View.VISIBLE);
        playlistRc.setVisibility(View.GONE);
        playlistBg.setVisibility(View.GONE);

        GenreAdapter adapter = new GenreAdapter(new ArrayList<>(genres), this::showTracksForGenre);
        genresRc.setAdapter(adapter);
    }

    private void showTracksForGenre(String genre) {
        setActiveTab(Tab.GENRES);
        favouritesTitle.setText("Жанр: " + genre);
        setSearchBarVisible(false);

        genresRc.setVisibility(View.GONE);
        playlistRc.setVisibility(View.VISIBLE);
        playlistBg.setVisibility(View.VISIBLE);

        currentPlaylist = new ArrayList<>();
        for (Track t : tracks) if (genre.equals(t.genre)) currentPlaylist.add(t);

        currentTrackAdapter = new TrackAdapter(
                currentPlaylist, this::startTrack, this::toggleFavourite,
                favouriteLinks, durationCacheMs);
        playlistRc.setAdapter(currentTrackAdapter);
        playlistRc.scrollToPosition(0);

        prefetchDurations(currentPlaylist, currentTrackAdapter);
    }

    private void showFavourites() {
        setActiveTab(Tab.FAVOURITES);
        favouritesTitle.setText("Избранное");
        setSearchBarVisible(false);

        genresRc.setVisibility(View.GONE);
        playlistRc.setVisibility(View.VISIBLE);
        playlistBg.setVisibility(View.VISIBLE);

        currentPlaylist = new ArrayList<>(favouriteTracks);
        currentTrackAdapter = new TrackAdapter(
                currentPlaylist, this::startTrack, this::toggleFavourite,
                favouriteLinks, durationCacheMs);
        playlistRc.setAdapter(currentTrackAdapter);
        playlistRc.scrollToPosition(0);

        prefetchDurations(currentPlaylist, currentTrackAdapter);
    }

    // ===== Поиск =====
    private void openSearchUI() {
        setActiveTab(Tab.SEARCH);
        favouritesTitle.setText("Поиск");
        setSearchBarVisible(true);

        searchInput.requestFocus();
        android.view.inputmethod.InputMethodManager imm =
                (android.view.inputmethod.InputMethodManager) activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(searchInput, android.view.inputmethod.InputMethodManager.SHOW_IMPLICIT);

        genresRc.setVisibility(View.GONE);
        playlistBg.setVisibility(View.VISIBLE);
        playlistRc.setVisibility(View.VISIBLE);

        currentPlaylist = new ArrayList<>();
        currentTrackAdapter = new TrackAdapter(
                currentPlaylist, this::startTrack, this::toggleFavourite,
                favouriteLinks, durationCacheMs);
        playlistRc.setAdapter(currentTrackAdapter);
    }

    private void performSearchLive(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        currentPlaylist.clear();

        if (!q.isEmpty()) {
            for (Track t : tracks) {
                String name = t.name == null ? "" : t.name.toLowerCase();
                String singer = t.singer == null ? "" : t.singer.toLowerCase();
                if (name.contains(q) || singer.contains(q)) currentPlaylist.add(t);
            }
            favouritesTitle.setText("Поиск: " + query + " (" + currentPlaylist.size() + ")");
        } else {
            favouritesTitle.setText("Поиск");
        }

        currentTrackAdapter.notifyDataSetChanged();
        prefetchDurations(currentPlaylist, currentTrackAdapter);
    }

    // ===== Избранное =====
    private void toggleFavourite(Track track) {
        if (favouriteLinks.contains(track.link)) {
            favouriteLinks.remove(track.link);
            favouriteTracks.removeIf(t -> t.link.equals(track.link));
            Toast.makeText(activity, "Удалено из избранного", Toast.LENGTH_SHORT).show();
        } else {
            favouriteLinks.add(track.link);
            if (!containsByLink(favouriteTracks, track.link)) favouriteTracks.add(track);
            Toast.makeText(activity, "Добавлено в избранное", Toast.LENGTH_SHORT).show();
        }
        if (currentTrackAdapter != null) currentTrackAdapter.notifyDataSetChanged();
    }

    private boolean containsByLink(List<Track> list, String link) {
        for (Track t : list) if (t.link.equals(link)) return true;
        return false;
    }

    // ===== Плеер =====
    private void startTrack(Track track) {
        currentIndex = currentPlaylist.indexOf(track);
        currentTrackName.setText(track.name);
        currentSinger.setText(track.singer);

        pushRecent(track);

        if (mode == Mode.SUBWOOFER) {
            // В режиме бумбокса — НЕ играем локально, вещаем в мир через RPC
            if (player != null) stopPlayer(); // освобождаем локальный плеер

            try {
                String title = buildTitle(track);
                TabletBridge.startBoombox(track.link, title);
            } catch (Throwable ignored) {}

            isPlaying = true;         // UI-состояние
            startEq();                // анимация полосок
            if (playPauseButtonIc != null)
                playPauseButtonIc.setImageResource(R.drawable.tablet_music_stop_ic);

            // Таймер времени в UI будет идти «виртуально»
            startProgressUpdater();
            return;
        }

        if (mode == Mode.BOOMBOX) {
            // В режиме бумбокса — НЕ играем локально, вещаем в мир через RPC
            if (player != null) stopPlayer(); // освобождаем локальный плеер

            try {
                String title = buildTitle(track);
                TabletBridge.startBoombox(track.link, title);
            } catch (Throwable ignored) {}

            isPlaying = true;         // UI-состояние
            startEq();                // анимация полосок
            if (playPauseButtonIc != null)
                playPauseButtonIc.setImageResource(R.drawable.tablet_music_stop_ic);

            // Таймер времени в UI будет идти «виртуально»
            startProgressUpdater();
            return;
        }

        // HEADPHONES: локальный плеер
        stopPlayer();
        try {
            player = new MediaPlayer();
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build());
            player.setDataSource(track.link);
            player.setOnPreparedListener(mp -> {
                endTimelineCount.setText(formatTime(mp.getDuration()));
                mp.start();
                isPlaying = true;
                startProgressUpdater();
                if (playPauseButtonIc != null)
                    playPauseButtonIc.setImageResource(R.drawable.tablet_music_stop_ic);
                startEq();
            });
            player.setOnCompletionListener(mp -> {
                pauseEq();
                isPlaying = false;
                playNext();
            });
            player.prepareAsync();

        } catch (Exception e) {
            Toast.makeText(activity, "Ошибка воспроизведения", Toast.LENGTH_SHORT).show();
        }
    }

    private void togglePlayPause() {
        if (mode == Mode.SUBWOOFER) {
            if (isPlaying) {
                // Остановить вещание бумбокса
                try { TabletBridge.stopBoombox(); } catch (Throwable ignored) {}
                isPlaying = false;
                pauseEq();
                if (playPauseButtonIc != null)
                    playPauseButtonIc.setImageResource(R.drawable.launcher_play_icon);
            } else {
                // Возобновить текущим треком (если выбран)
                if (currentIndex >= 0 && currentIndex < currentPlaylist.size()) {
                    Track t = currentPlaylist.get(currentIndex);
                    try {
                        String title = buildTitle(t);
                        TabletBridge.startBoombox(t.link, title);
                    } catch (Throwable ignored) {}
                    isPlaying = true;
                    startEq();
                    if (playPauseButtonIc != null)
                        playPauseButtonIc.setImageResource(R.drawable.tablet_music_stop_ic);
                    startProgressUpdater();
                }
            }
            return;
        }
        if (mode == Mode.BOOMBOX) {
            if (isPlaying) {
                // Остановить вещание бумбокса
                try { TabletBridge.stopBoombox(); } catch (Throwable ignored) {}
                isPlaying = false;
                pauseEq();
                if (playPauseButtonIc != null)
                    playPauseButtonIc.setImageResource(R.drawable.launcher_play_icon);
            } else {
                // Возобновить текущим треком (если выбран)
                if (currentIndex >= 0 && currentIndex < currentPlaylist.size()) {
                    Track t = currentPlaylist.get(currentIndex);
                    try {
                        String title = buildTitle(t);
                        TabletBridge.startBoombox(t.link, title);
                    } catch (Throwable ignored) {}
                    isPlaying = true;
                    startEq();
                    if (playPauseButtonIc != null)
                        playPauseButtonIc.setImageResource(R.drawable.tablet_music_stop_ic);
                    startProgressUpdater();
                }
            }
            return;
        }

        // HEADPHONES
        if (player == null) return;
        if (player.isPlaying()) {
            player.pause();
            pauseEq();
            isPlaying = false;
            if (playPauseButtonIc != null)
                playPauseButtonIc.setImageResource(R.drawable.launcher_play_icon);
        } else {
            player.start();
            startEq();
            isPlaying = true;
            if (playPauseButtonIc != null)
                playPauseButtonIc.setImageResource(R.drawable.tablet_music_stop_ic);
            startProgressUpdater();
        }
    }

    private void playNext() {
        if (currentPlaylist.isEmpty()) return;
        int next = (currentIndex + 1) % currentPlaylist.size();
        startTrack(currentPlaylist.get(next));
    }

    private void playPrevious() {
        if (currentPlaylist.isEmpty()) return;
        int prev = (currentIndex - 1 + currentPlaylist.size()) % currentPlaylist.size();
        startTrack(currentPlaylist.get(prev));
    }

    private void stopPlayer() {
        if (player != null) {
            try { player.stop(); } catch (Exception ignored) {}
            try { player.release(); } catch (Exception ignored) {}
            player = null;
            isPlaying = false;
            stopEq();
        }
    }

    private void startProgressUpdater() {
        handler.postDelayed(new Runnable() {
            @Override public void run() {
                if (player != null && isPlaying) {
                    int pos = player.getCurrentPosition();
                    int dur = player.getDuration();
                    if (dur > 0) {
                        int percent = (int) ((pos * 100L) / dur);
                        timelineProgress.setProgress(percent);
                    }
                    updateStartTime(pos);
                    handler.postDelayed(this, 1000);
                }
            }
        }, 1000);
    }

    private void updateStartTime(int ms) { startTimelineCount.setText(formatTime(ms)); }

    private static String formatTime(int ms) {
        int totalSec = ms / 1000;
        int m = totalSec / 60;
        int s = totalSec % 60;
        return String.format(Locale.US, "%d:%02d", m, s);
    }

    // ===== Эквалайзер =====
    private void startEq()  { if (eqView != null) { eqView.setVisibility(View.VISIBLE); eqView.start(); } }
    private void pauseEq()  { if (eqView != null) eqView.pause(); }
    private void stopEq()   { if (eqView != null) eqView.stop();  }

    // ===== Метаданные длительности =====
    private void prefetchDurations(List<Track> list, TrackAdapter adapterToNotify) {
        for (int i = 0; i < list.size(); i++) {
            Track t = list.get(i);
            if (durationCacheMs.containsKey(t.link)) continue;

            final int pos = i;
            metaExec.submit(() -> {
                Integer dur = fetchDurationMs(t.link);
                if (dur != null) {
                    durationCacheMs.put(t.link, dur);
                    handler.post(() -> adapterToNotify.notifyItemChanged(pos));
                }
            });
        }
    }

    private Integer fetchDurationMs(String url) {
        MediaMetadataRetriever mmr = new MediaMetadataRetriever();
        try {
            mmr.setDataSource(url, new java.util.HashMap<String, String>());
            String durStr = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (durStr != null) return Integer.parseInt(durStr);
        } catch (Throwable ignored) {
        } finally {
            try { mmr.release(); } catch (Exception ignored) {}
        }
        return null;
    }

    // ===== История =====
    private void pushRecent(Track t) {
        recentTracks.removeIf(x -> x.link.equals(t.link));
        recentTracks.addFirst(t);
        while (recentTracks.size() > RECENT_LIMIT) recentTracks.removeLast();
    }

    // ===== Вкладки/режим =====
    private void setActiveTab(Tab tab) {
        if (isCategoryActive != null)   isCategoryActive.setVisibility(tab == Tab.GENRES      ? View.VISIBLE : View.GONE);
        if (isFavouritesActive != null) isFavouritesActive.setVisibility(tab == Tab.FAVOURITES ? View.VISIBLE : View.GONE);
        if (isSearchActive != null)     isSearchActive.setVisibility(tab == Tab.SEARCH        ? View.VISIBLE : View.GONE);
    }

    private void toggleModePopup(boolean show) {
        if (chooseModeContainer == null) return;
        if (show) {
            chooseModeContainer.setScaleX(0.94f);
            chooseModeContainer.setScaleY(0.94f);
            chooseModeContainer.setAlpha(0f);
            chooseModeContainer.setVisibility(View.VISIBLE);
            chooseModeContainer.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(120).start();
        } else {
            chooseModeContainer.animate().alpha(0f).setDuration(100)
                    .withEndAction(() -> chooseModeContainer.setVisibility(View.GONE))
                    .start();
        }
        applyModeVisual();
    }

    private void selectMode(Mode m) {
        Mode prev = this.mode;
        this.mode = m;
        applyModeVisual();
        toggleModePopup(false);

        if (prev == Mode.BOOMBOX && prev != m) {
            try { TabletBridge.stopBoombox(); } catch (Throwable ignored) {}
            TabletBridge.setBoomboxMode(false);
        }
        if (prev == Mode.SUBWOOFER && prev != m) {
            try { TabletBridge.stopBoombox(); } catch (Throwable ignored) {}
            TabletBridge.setSubwooferMode(false);
        }

        if (m == Mode.BOOMBOX) {
            // если уже выбран трек — сразу вещаем через RPC
            String curTitle = currentTrackName != null ? String.valueOf(currentTrackName.getText()) : "";
            String curUrl = (currentIndex >= 0 && currentIndex < currentPlaylist.size())
                    ? currentPlaylist.get(currentIndex).link : "";
            if (curUrl != null && !curUrl.isEmpty()) {
                try { TabletBridge.startBoombox(curUrl, curTitle.isEmpty() && currentIndex >= 0
                        ? buildTitle(currentPlaylist.get(currentIndex)) : curTitle); } catch (Throwable ignored) {}
            }
            Toast.makeText(activity, "Режим: Бумбокс", Toast.LENGTH_SHORT).show();
            TabletBridge.setBoomboxMode(true);
        } else if (m == Mode.SUBWOOFER) {
            // если уже выбран трек — сразу вещаем через RPC
            String curTitle = currentTrackName != null ? String.valueOf(currentTrackName.getText()) : "";
            String curUrl = (currentIndex >= 0 && currentIndex < currentPlaylist.size())
                    ? currentPlaylist.get(currentIndex).link : "";
            if (curUrl != null && !curUrl.isEmpty()) {
                try { TabletBridge.startBoombox(curUrl, curTitle.isEmpty() && currentIndex >= 0
                        ? buildTitle(currentPlaylist.get(currentIndex)) : curTitle); } catch (Throwable ignored) {}
            }
            Toast.makeText(activity, "Режим: Сабвуфер", Toast.LENGTH_SHORT).show();
            TabletBridge.setSubwooferMode(true);
        } else {
            Toast.makeText(activity, "Режим: Наушники", Toast.LENGTH_SHORT).show();
        }
    }

    private String buildTitle(Track t) {
        String n = t != null && t.name != null ? t.name : "";
        String s = t != null && t.singer != null ? t.singer : "";
        if (n.isEmpty() && s.isEmpty()) return "";
        if (n.isEmpty()) return s;
        if (s.isEmpty()) return n;
        return n + " — " + s;
    }

    private void applyModeVisual() {
        if (playTypeIcon != null) {
            switch (mode) {
                case HEADPHONES:
                    playTypeIcon.setImageResource(R.drawable.tablet_music_headphone_icon);
                    break;
                case BOOMBOX:
                    playTypeIcon.setImageResource(R.drawable.tablet_music_boombox_icon);
                    break;
                case SUBWOOFER:
                    playTypeIcon.setImageResource(R.drawable.tablet_music_car_boombox_icon);
                    break;
            }
        }

        setModeCardBackground(headphoneButton, mode == Mode.HEADPHONES);
        setModeCardBackground(boomboxButton,   mode == Mode.BOOMBOX);
        setModeCardBackground(subwooferButton, mode == Mode.SUBWOOFER);
    }

    private void setModeCardBackground(View card, boolean selected) {
        if (card == null) return;
        card.setBackgroundResource(selected
                ? R.drawable.tablet_music_choose_mode_enabled_bg
                : R.drawable.tablet_music_choose_mode_disabled_bg);
        card.animate().scaleX(selected ? 1.04f : 1f).scaleY(selected ? 1.04f : 1f).setDuration(120).start();
        card.setAlpha(selected ? 1f : 0.85f);
    }

    // ===== Поиск UI =====
    private void buildSearchBar() {
        searchBar = new ConstraintLayout(activity);
        searchBar.setId(View.generateViewId());
        searchBar.setBackgroundColor(0x00FFFFFF);

        ImageView searchIcon = new ImageView(activity);
        searchIcon.setId(View.generateViewId());
        searchIcon.setImageResource(R.drawable.tablet_music_search);
        searchIcon.setAlpha(0.85f);

        searchInput = new EditText(activity);
        searchInput.setId(View.generateViewId());
        searchInput.setHint("Название или исполнитель");
        searchInput.setSingleLine(true);
        searchInput.setBackgroundResource(R.drawable.tablet_music_search_field_bg);
        searchInput.setTextColor(0xFF111111);
        searchInput.setHintTextColor(0xFF9A9A9A);
        searchInput.setTextSize(14);
        searchInput.setPadding(dp(36), dp(6), dp(34), dp(6));
        searchInput.setImeOptions(searchInput.getImeOptions() | EditorInfo.IME_FLAG_NO_EXTRACT_UI);

        searchClear = new ImageView(activity);
        searchClear.setId(View.generateViewId());
        searchClear.setImageResource(R.drawable.tablet_music_exit_icon);
        searchClear.setAlpha(0.7f);
        setClickWithEffect(searchClear, () -> searchInput.setText(""), Effect.PULSE);

        searchBar.addView(searchInput);
        searchBar.addView(searchIcon);
        searchBar.addView(searchClear);

        androidx.constraintlayout.widget.ConstraintSet in = new androidx.constraintlayout.widget.ConstraintSet();
        in.clone(searchBar);

        in.connect(searchInput.getId(), androidx.constraintlayout.widget.ConstraintSet.START,
                androidx.constraintlayout.widget.ConstraintSet.PARENT_ID,
                androidx.constraintlayout.widget.ConstraintSet.START);
        in.connect(searchInput.getId(), androidx.constraintlayout.widget.ConstraintSet.END,
                androidx.constraintlayout.widget.ConstraintSet.PARENT_ID,
                androidx.constraintlayout.widget.ConstraintSet.END);
        in.connect(searchInput.getId(), androidx.constraintlayout.widget.ConstraintSet.TOP,
                androidx.constraintlayout.widget.ConstraintSet.PARENT_ID,
                androidx.constraintlayout.widget.ConstraintSet.TOP);
        in.connect(searchInput.getId(), androidx.constraintlayout.widget.ConstraintSet.BOTTOM,
                androidx.constraintlayout.widget.ConstraintSet.PARENT_ID,
                androidx.constraintlayout.widget.ConstraintSet.BOTTOM);
        in.constrainHeight(searchInput.getId(), dp(36));

        in.connect(searchIcon.getId(), androidx.constraintlayout.widget.ConstraintSet.START,
                searchInput.getId(), androidx.constraintlayout.widget.ConstraintSet.START, dp(10));
        in.connect(searchIcon.getId(), androidx.constraintlayout.widget.ConstraintSet.TOP,
                searchInput.getId(), androidx.constraintlayout.widget.ConstraintSet.TOP);
        in.connect(searchIcon.getId(), androidx.constraintlayout.widget.ConstraintSet.BOTTOM,
                searchInput.getId(), androidx.constraintlayout.widget.ConstraintSet.BOTTOM);
        in.constrainWidth(searchIcon.getId(), dp(18));
        in.constrainHeight(searchIcon.getId(), dp(18));

        in.connect(searchClear.getId(), androidx.constraintlayout.widget.ConstraintSet.END,
                searchInput.getId(), androidx.constraintlayout.widget.ConstraintSet.END, dp(10));
        in.connect(searchClear.getId(), androidx.constraintlayout.widget.ConstraintSet.TOP,
                searchInput.getId(), androidx.constraintlayout.widget.ConstraintSet.TOP);
        in.connect(searchClear.getId(), androidx.constraintlayout.widget.ConstraintSet.BOTTOM,
                searchInput.getId(), androidx.constraintlayout.widget.ConstraintSet.BOTTOM);
        in.constrainWidth(searchClear.getId(), dp(18));
        in.constrainHeight(searchClear.getId(), dp(18));
        in.applyTo(searchBar);

        root.addView(searchBar);
        ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.MATCH_CONSTRAINT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        lp.startToStart = R.id.playlist_background;
        lp.endToEnd     = R.id.playlist_background;
        lp.topToTop     = R.id.playlist_background;
        lp.leftMargin   = dp(12);
        lp.rightMargin  = dp(12);
        lp.topMargin    = dp(12);
        searchBar.setLayoutParams(lp);

        searchInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { performSearchLive(s.toString()); }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void setSearchBarVisible(boolean visible) {
        if (searchBar == null) return;
        searchBar.setVisibility(visible ? View.VISIBLE : View.GONE);

        ConstraintLayout.LayoutParams listLp =
                (ConstraintLayout.LayoutParams) playlistRc.getLayoutParams();
        if (visible) {
            listLp.topToTop    = R.id.playlist_background;
            listLp.topMargin   = dp(12) + dp(36) + dp(10);
        } else {
            listLp.topToTop  = R.id.playlist_background;
            listLp.topMargin = 0;
        }
        playlistRc.setLayoutParams(listLp);
    }

    // ===== Время/батарея =====
    private void registerTimeAndBattery() {
        if (receiversRegistered) return;
        try {
            IntentFilter tf = new IntentFilter();
            tf.addAction(Intent.ACTION_TIME_TICK);
            tf.addAction(Intent.ACTION_TIME_CHANGED);
            tf.addAction(Intent.ACTION_TIMEZONE_CHANGED);
            activity.registerReceiver(timeReceiver, tf);
        } catch (Exception ignored) {}
        try {
            IntentFilter bf = new IntentFilter(Intent.ACTION_BATTERY_CHANGED);
            Intent sticky = activity.registerReceiver(batteryReceiver, bf);
            if (sticky != null) updateBatteryFrom(sticky);
        } catch (Exception ignored) {}
        receiversRegistered = true;
    }

    private void unregisterTimeAndBattery() {
        if (!receiversRegistered) return;
        try { activity.unregisterReceiver(timeReceiver); } catch (Exception ignored) {}
        try { activity.unregisterReceiver(batteryReceiver); } catch (Exception ignored) {}
        receiversRegistered = false;
    }

    private void updateTimeNow() {
        if (tvTime == null) return;
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        tvTime.setText(sdf.format(new Date()));
    }

    private void updateBatteryFrom(Intent intent) {
        if (ivBattery == null || intent == null) return;
        int level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
        int pct = 0;
        if (level >= 0 && scale > 0) pct = Math.round(level * 100f / scale);

        int status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1);
        boolean charging = status == BatteryManager.BATTERY_STATUS_CHARGING
                || status == BatteryManager.BATTERY_STATUS_FULL;

        if (charging) {
            ivBattery.setImageResource(R.drawable.tablet_battery_charge);
            return;
        }

        if (pct >= 90)      ivBattery.setImageResource(R.drawable.tablet_battery_full);
        else if (pct >= 75) ivBattery.setImageResource(R.drawable.tablet_battery_75);
        else if (pct >= 50) ivBattery.setImageResource(R.drawable.tablet_battery_50);
        else if (pct >= 25) ivBattery.setImageResource(R.drawable.tablet_battery_25);
        else                ivBattery.setImageResource(R.drawable.tablet_battery_low);
    }

    // ===== Общие helpers =====
    private enum Effect { PULSE, NUDGE_LEFT, NUDGE_RIGHT }

    private void setClickWithEffect(View v, Runnable action, Effect effect) {
        if (v == null) return;
        v.setOnClickListener(view -> {
            switch (effect) {
                case PULSE:
                    view.animate().cancel();
                    view.animate().scaleX(0.92f).scaleY(0.92f).alpha(0.9f).setDuration(70)
                            .withEndAction(() -> view.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(90).start())
                            .start();
                    break;
                case NUDGE_LEFT:
                    view.animate().cancel();
                    view.animate().translationX(-dp(6)).setDuration(60)
                            .withEndAction(() -> view.animate().translationX(0f).setDuration(90).start())
                            .start();
                    break;
                case NUDGE_RIGHT:
                    view.animate().cancel();
                    view.animate().translationX(dp(6)).setDuration(60)
                            .withEndAction(() -> view.animate().translationX(0f).setDuration(90).start())
                            .start();
                    break;
            }
            try { action.run(); } catch (Throwable ignored) {}
        });
    }

    private int dp(int v) {
        float d = activity.getResources().getDisplayMetrics().density;
        return (int) (v * d + 0.5f);
    }
}
//////////////////////////////////////
/// Created by cross on 29.04.2025////
//////////////////////////////////////
