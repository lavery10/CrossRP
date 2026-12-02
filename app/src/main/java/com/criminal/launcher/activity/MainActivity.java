// Echo Cross
// Telegram: @tasjJson
package com.criminal.launcher.activity;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;

import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.criminal.launcher.other.CustomNotifiers;
import com.criminal.moscow.R;
import com.criminal.moscow.core.Samp;
import com.criminal.moscow.gui.tablet.GameTabletMusic;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public class MainActivity extends Samp {

    private static native void nativeUpdateClientName(String nick);


    private static final String TAG = "LauncherNet";
    private static final int REQUEST_CODE_PERMISSIONS = 1000;

    private static final String PREFS = "launcher_prefs";
    private static final String PREF_SELECTED_CHAR = "selected_character";

    private static final String PREF_SLOT_NICK_1 = "slot_nick_1";
    private static final String PREF_SLOT_NICK_2 = "slot_nick_2";
    private static final String PREF_SLOT_NICK_3 = "slot_nick_3";

    private static final String PREF_SLOT_SKIN_1 = "slot_skin_1";
    private static final String PREF_SLOT_SKIN_2 = "slot_skin_2";
    private static final String PREF_SLOT_SKIN_3 = "slot_skin_3";

    private static final String DEFAULT_NICK = "Nick_Name";
    private static final int DEFAULT_LAUNCHER_SKIN = 94;
    private static final Pattern NICK_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,24}$");

    private static final String GAME_PACKAGE_ID = "com.criminal.moscow";

    private static final String REQ_TAG_PLAYER_INFO = "req_player_info";

    private SoundPool soundPool;
    private int soundClick;
    private Animation clickAnim;

    private View launcherRoot;
    private View launcherUiRoot;

    private View loaderRoot;
    private TextView loaderTitle;

    private View tgBindOverlay;
    private View tgBindDialog;
    private TextView tgBindTitle;
    private TextView tgBindNickText;
    private TextView tgBindHint;
    private View tgBindConfirm;
    private View tgBindCancel;

    private String pendingBindNick = null;
    private int pendingBindSlot = 1;

    private View playBtn;
    private ImageView socialYT, socialVK, topUpBtn;

    private TextView accountName;
    private TextView coinCount;
    private View vipBadge;
    private TextView adminBadge;
    private TextView playerLevel;

    private View accountOverlayRoot;
    private ImageView overlayBackButton;
    private View overlayLinkedContainer;
    private EditText overlayNicknameValue;
    private View overlaySaveNicknameButton;

    private View playerNicknameContainer;

    private ImageView character1, character2, character3;
    private TextView characterNumber1, characterNumber2, characterNumber3;

    private int selectedCharacter = 1;

    private boolean launcherModeEnabled = true;
    private boolean hideBindOverlayOnResume = false;


    private final Handler handler = new Handler(Looper.getMainLooper());
    private RequestQueue queue;

    private static final String PLAYER_INFO_URL = "https://wh27264.web2.maze-tech.ru/player_info.php";


    private static final String ACCESS_URL = "https://wh27264.web2.maze-tech.ru/launcher_access.php";
    private static final String TG_BOT_USERNAME = "volya_mobile_bot";
    private static final String TG_DEEPLINK_BASE = "https://t.me/" + TG_BOT_USERNAME + "?start=";
    private static final String REQ_TAG_ACCESS = "access_check";

    private static final String YT_URL = "https://forum.volya-mobile.ru";
    private static final String VK_URL = "https://vk.com/";
    private static final String TOPUP_URL = "https://google.com/";

    private String lastInfoNick = "";
    private int lastAppliedLauncherSkin = -1;
    private String lastAppliedLauncherSkinNick = "";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.READ_EXTERNAL_STORAGE,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.INTERNET
        }, REQUEST_CODE_PERMISSIONS);

        GameTabletMusic.init(this);

        try { clickAnim = AnimationUtils.loadAnimation(this, R.anim.button_click); }
        catch (Exception ignored) { clickAnim = null; }

        try {
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            soundPool = new SoundPool.Builder().setMaxStreams(2).setAudioAttributes(attrs).build();
        } catch (Throwable t) {
            soundPool = null;
        }

        try {
            if (soundPool != null) soundClick = soundPool.load(this, R.raw.clicks, 1);
        } catch (Throwable ignored) { }

        queue = Volley.newRequestQueue(this);

        try {
            setLauncherModeEnabled(true);
            launcherModeEnabled = true;
        } catch (Throwable t) {
            Log.e(TAG, "setLauncherModeEnabled fail", t);
        }

        if (mAndroidUI == null) {
            launcherRoot = LayoutInflater.from(this).inflate(R.layout.cross_main, null, false);
            setContentView(launcherRoot);
        } else {
            launcherRoot = LayoutInflater.from(this).inflate(R.layout.cross_main, mAndroidUI, false);
            mAndroidUI.addView(launcherRoot);
        }

        initViews(launcherRoot);

        selectedCharacter = loadSelectedCharacter();
        ensureSlotNick(1);
        ensureSlotNick(2);
        ensureSlotNick(3);
        ensureSlotSkin(1);
        ensureSlotSkin(2);
        ensureSlotSkin(3);
        sanitizeDuplicateSlotsOnBoot();

        updateCharacterUi();
        applySelectedSlotNickToHud();
        applySelectedSlotNickToIni();
    }

    @Override
    public void onResume() {
        super.onResume();

        if (hideBindOverlayOnResume) {
            hideBindOverlayOnResume = false;
            showBotOfferOverlay(false, null, 1);
        }

        if (launcherModeEnabled) {
            try { setLauncherModeEnabled(true); } catch (Throwable ignored) { }
            try {
                View hud = findViewById(R.id.hud);
                if (hud != null) hud.setVisibility(View.GONE);
            } catch (Throwable ignored) { }

            applySelectedSlotNickToIni();
        }

    }


    @Override
    public void onDestroy() {
        handler.removeCallbacksAndMessages(null);

        if (queue != null) {
            try { queue.cancelAll(REQ_TAG_PLAYER_INFO); } catch (Exception ignored) { }
        }

        if (soundPool != null) {
            try { soundPool.release(); } catch (Exception ignored) { }
            soundPool = null;
        }

        try {
            setLauncherModeEnabled(false);
            launcherModeEnabled = false;
        } catch (Throwable ignored) { }

        if (mAndroidUI != null && launcherRoot != null) {
            try { mAndroidUI.removeView(launcherRoot); } catch (Exception ignored) { }
        }

        super.onDestroy();
    }

    public void onNicknameChanged(String newNick) {
        if (newNick == null) newNick = "";
        newNick = safeNick(newNick);
        if (!isNickValid(newNick)) return;
        if (isNickDuplicateAcrossSlots(newNick, selectedCharacter)) return;

        setSlotNick(selectedCharacter, newNick);
        setSlotSkin(selectedCharacter, DEFAULT_LAUNCHER_SKIN);

        applySelectedSlotNickToHud();
        applySelectedSlotNickToIni();
        updateCharacterUi();
    }

    private void initViews(View root) {
        launcherUiRoot = root.findViewById(R.id.launcherUiRoot);

        loaderRoot = root.findViewById(R.id.loader);
        loaderTitle = root.findViewById(R.id.loaderTitle);
        if (loaderRoot != null) loaderRoot.setVisibility(View.GONE);

        tgBindOverlay = root.findViewById(R.id.tgBindOverlay);
        tgBindDialog = root.findViewById(R.id.tgBindDialog);
        tgBindTitle = root.findViewById(R.id.tgBindTitle);
        tgBindNickText = root.findViewById(R.id.tgBindNickText);
        tgBindHint = root.findViewById(R.id.tgBindHint);
        tgBindConfirm = root.findViewById(R.id.tgBindConfirm);
        tgBindCancel = root.findViewById(R.id.tgBindCancel);

        if (tgBindOverlay != null) tgBindOverlay.setVisibility(View.GONE);

        if (tgBindConfirm != null) {
            tgBindConfirm.setOnClickListener(v -> {
                v.startAnimation(clickAnim);
                String nick = pendingBindNick != null ? pendingBindNick : getSlotNick(selectedCharacter);
                int slot = pendingBindNick != null ? pendingBindSlot : selectedCharacter;
                openTelegramBot(nick, slot);
            });
        }

        if (tgBindCancel != null) {
            tgBindCancel.setOnClickListener(v -> {
                v.startAnimation(clickAnim);
                showBotOfferOverlay(false, null, 1);
            });
        }

        if (launcherUiRoot != null) launcherUiRoot.setVisibility(View.VISIBLE);

        playBtn = root.findViewById(R.id.launcherMainPlayBtn);
        topUpBtn = root.findViewById(R.id.topUpBtn);

        socialYT = root.findViewById(R.id.socialYT);
        socialVK = root.findViewById(R.id.socialVK);

        accountName = root.findViewById(R.id.mainAccountName);

        coinCount = root.findViewById(R.id.coinCount);
        vipBadge = root.findViewById(R.id.playerVipStatus);
        adminBadge = root.findViewById(R.id.adminBadge);
        playerLevel = root.findViewById(R.id.playerLevel);

        accountOverlayRoot = root.findViewById(R.id.accountOverlayRoot);
        if (accountOverlayRoot != null) {
            overlayBackButton = accountOverlayRoot.findViewById(R.id.backButton);
            overlayLinkedContainer = accountOverlayRoot.findViewById(R.id.linkedContainer);
            overlayNicknameValue = accountOverlayRoot.findViewById(R.id.nicknameValue);
            overlaySaveNicknameButton = accountOverlayRoot.findViewById(R.id.saveNicknameButton);
            accountOverlayRoot.setVisibility(View.GONE);
        }

        playerNicknameContainer = root.findViewById(R.id.playerNicknameContainer);

        character1 = root.findViewById(R.id.character1);
        character2 = root.findViewById(R.id.character2);
        character3 = root.findViewById(R.id.character3);

        characterNumber1 = root.findViewById(R.id.characterNumber1);
        characterNumber2 = root.findViewById(R.id.characterNumber2);
        characterNumber3 = root.findViewById(R.id.characterNumber3);

        bindClick(playBtn, this::onClickPlay);

        bindClick(socialYT, () -> openUrl(YT_URL));
        bindClick(socialVK, () -> openUrl(VK_URL));
        bindClick(topUpBtn, () -> openUrl(TOPUP_URL));

        bindClick(playerNicknameContainer, this::openAccountOverlay);

        if (accountOverlayRoot != null) {
            accountOverlayRoot.setOnClickListener(v -> {
                startClickAnim(v);
                playClick();
                closeAccountOverlay();
            });
        }

        if (overlayLinkedContainer != null) overlayLinkedContainer.setOnClickListener(v -> { });

        bindClick(overlayBackButton, this::closeAccountOverlay);
        bindClick(overlaySaveNicknameButton, this::saveNicknameFromOverlay);

        bindClick(character1, () -> onSelectCharacter(1));
        bindClick(character2, () -> onSelectCharacter(2));
        bindClick(character3, () -> onSelectCharacter(3));

        if (vipBadge != null) vipBadge.setVisibility(View.GONE);
        if (adminBadge != null) adminBadge.setVisibility(View.GONE);
        if (playerLevel != null) playerLevel.setVisibility(View.GONE);
        if (coinCount != null) coinCount.setText("0 ₽");
    }

    private void onClickPlay() {
        String nick = getSlotNick(selectedCharacter);
        if (TextUtils.isEmpty(nick)) {
            Toast.makeText(this, "Выберите персонажа", Toast.LENGTH_SHORT).show();
            return;
        }

        nick = nick.trim();
        if (nick.length() < 3) {
            Toast.makeText(this, "Ник слишком короткий", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedCharacter == 0) {
            Toast.makeText(this, "Выберите слот", Toast.LENGTH_SHORT).show();
            return;
        }

        saveNickToIni(nick);
        try { nativeUpdateClientName(nick); } catch (Throwable ignored) { }

        showLoadingOverlay(true, "Проверка привязки…");
        checkAccessAndStart(nick, selectedCharacter);
    }

    private void onSelectCharacter(int idx) {
        if (idx < 1) idx = 1;
        if (idx > 3) idx = 3;

        selectedCharacter = idx;
        saveSelectedCharacter(idx);

        updateCharacterUi();
        applySelectedSlotNickToHud();
        applySelectedSlotNickToIni();
    }

    private void applySelectedSlotNickToIni() {
        String nick = safeNick(getSlotNick(selectedCharacter));
        if (!isRealNick(nick)) return;
        try { nativeUpdateClientName(nick); } catch (Throwable ignored) { }
        try { saveNickToIni(nick); } catch (Throwable ignored) { }
    }


    private void applySelectedSlotNickToHud() {
        String nick = safeNick(getSlotNick(selectedCharacter));
        if (nick.isEmpty()) nick = DEFAULT_NICK;

        if (accountName != null) accountName.setText(nick);

        int cachedSkin = isRealNick(nick) ? getSlotSkin(selectedCharacter) : DEFAULT_LAUNCHER_SKIN;
        applyLauncherSkin(cachedSkin, nick);

        loadPlayerInfoForNick(nick);

        if (!isRealNick(nick)) clearPlayerInfoUi();
    }

    private void updateCharacterUi() {
        applySlotViewState(1, character1, characterNumber1, selectedCharacter == 1);
        applySlotViewState(2, character2, characterNumber2, selectedCharacter == 2);
        applySlotViewState(3, character3, characterNumber3, selectedCharacter == 3);
    }

    private void applySlotViewState(int slot, ImageView slotView, TextView slotBadge, boolean selected) {
        boolean filled = isRealNick(safeNick(getSlotNick(slot)));

        if (slotBadge != null) {
            slotBadge.setVisibility(View.VISIBLE);
            slotBadge.setText(filled ? String.valueOf(slot) : "+");
        }

        if (slotView != null) {
            int drawable;
            if (filled) {
                drawable = selected ? R.drawable.launcher_lobby_exist_character_active_button
                        : R.drawable.launcher_lobby_exist_character_default_button;
            } else {
                drawable = R.drawable.launcher_lobby_add_new_character_default_button;
            }
            slotView.setImageResource(drawable);
            slotView.setAlpha(selected ? 1f : 0.72f);
            slotView.animate().scaleX(selected ? 1.08f : 1f).scaleY(selected ? 1.08f : 1f).setDuration(120).start();
        }
    }

    private void loadPlayerInfoForNick(String nick) {
        nick = safeNick(nick);

        if (!isRealNick(nick)) {
            lastInfoNick = "";
            clearPlayerInfoUi();
            return;
        }

        if (nick.equals(lastInfoNick)) return;
        lastInfoNick = nick;

        final String requestNick = nick;
        final int requestSlot = selectedCharacter;

        if (queue != null) {
            try { queue.cancelAll(REQ_TAG_PLAYER_INFO); } catch (Exception ignored) { }
        }

        String url = PLAYER_INFO_URL + "?nick=" + Uri.encode(requestNick);
        Log.d(TAG, "player_info " + url);

        Log.d(TAG, "ACCESS url=" + url);

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, url, null,
                r -> {
                    boolean ok = r.optBoolean("ok", false);
                    JSONObject res = r.optJSONObject("result");
                    if (!ok || res == null) {
                        if (requestSlot == selectedCharacter && safeNick(getSlotNick(selectedCharacter)).equals(requestNick)) {
                            clearPlayerInfoUi();
                        }
                        return;
                    }

                    int skin = res.optInt("skin", DEFAULT_LAUNCHER_SKIN);
                    if (skin < 0 || skin > 311) skin = DEFAULT_LAUNCHER_SKIN;
                    setSlotSkin(requestSlot, skin);

                    if (requestSlot != selectedCharacter) return;
                    String currentNick = safeNick(getSlotNick(selectedCharacter));
                    if (!currentNick.equals(requestNick)) return;

                    applyLauncherSkin(skin, requestNick);

                    int money = res.optInt("money", 0);
                    int admin = res.optInt("admin", 0);
                    int vip = res.optInt("vip", 0);
                    int level = res.optInt("level", 0);
                    String prefix = res.optString("prefix", "");

                    if (coinCount != null) coinCount.setText(money + " ₽");

                    if (adminBadge != null) {
                        if (admin > 0) {
                            adminBadge.setVisibility(View.VISIBLE);
                            String p = prefix != null && !prefix.isEmpty() ? (prefix + " ") : "";
                            adminBadge.setText(p + "Admin " + admin);
                        } else {
                            adminBadge.setVisibility(View.GONE);
                        }
                    }

                    if (vipBadge != null) vipBadge.setVisibility(vip > 0 ? View.VISIBLE : View.GONE);

                    if (playerLevel != null) {
                        if (level > 0) {
                            playerLevel.setVisibility(View.VISIBLE);
                            playerLevel.setText(String.valueOf(level));
                        } else {
                            playerLevel.setVisibility(View.GONE);
                        }
                    }
                },
                e -> {
                    Log.e(TAG, "player_info fail " + formatVolleyError(e));
                    if (requestSlot != selectedCharacter) return;
                    String currentNick = safeNick(getSlotNick(selectedCharacter));
                    if (!currentNick.equals(requestNick)) return;
                    clearPlayerInfoUi();
                }) {
            @Override
            public Map<String, String> getHeaders() {
                return new HashMap<>();
            }
        };

        req.setTag(REQ_TAG_PLAYER_INFO);
        req.setRetryPolicy(new DefaultRetryPolicy(7000, 0, 1f));
        if (queue != null) queue.add(req);
    }

    private void applyLauncherSkin(int skinId, String nick) {
        int s = skinId;
        if (s < 0 || s > 311) s = DEFAULT_LAUNCHER_SKIN;

        String n = nick == null ? "" : nick;

        if (s == lastAppliedLauncherSkin && n.equals(lastAppliedLauncherSkinNick)) return;

        lastAppliedLauncherSkin = s;
        lastAppliedLauncherSkinNick = n;

        try {
            setCharacterSkin(s);
        } catch (Throwable t) {
            Log.e(TAG, "setCharacterSkin fail skin=" + s, t);
        }
    }

    private void clearPlayerInfoUi() {
        if (coinCount != null) coinCount.setText("0 ₽");
        if (vipBadge != null) vipBadge.setVisibility(View.GONE);
        if (adminBadge != null) adminBadge.setVisibility(View.GONE);
        if (playerLevel != null) playerLevel.setVisibility(View.GONE);
        applyLauncherSkin(DEFAULT_LAUNCHER_SKIN, "");
    }

    private void openAccountOverlay() {
        if (accountOverlayRoot == null) return;

        String nick = safeNick(getSlotNick(selectedCharacter));

        if (overlayNicknameValue != null) {
            overlayNicknameValue.setText(nick.equals(DEFAULT_NICK) ? "" : nick);
            overlayNicknameValue.setSelection(overlayNicknameValue.getText().length());
            overlayNicknameValue.requestFocus();
            showKeyboard(overlayNicknameValue);
        }

        showOverlayAnimated(accountOverlayRoot);
        bringLauncherUiToFront();
    }

    private void closeAccountOverlay() {
        if (accountOverlayRoot == null) return;
        hideKeyboard();
        hideOverlayAnimated(accountOverlayRoot);
    }

    private void saveNicknameFromOverlay() {
        if (overlayNicknameValue == null) return;

        String newNick = overlayNicknameValue.getText() != null ? overlayNicknameValue.getText().toString() : "";
        newNick = safeNick(newNick);

        if (!isNickValid(newNick)) {
            CustomNotifiers.show(this, "Ник: 3-24 символа, только A-Z a-z 0-9 и _");
            return;
        }

        if (isNickDuplicateAcrossSlots(newNick, selectedCharacter)) {
            CustomNotifiers.show(this, "Такой ник уже занят в другом слоте.");
            return;
        }

        setSlotNick(selectedCharacter, newNick);
        setSlotSkin(selectedCharacter, DEFAULT_LAUNCHER_SKIN);

        applySelectedSlotNickToHud();
        closeAccountOverlay();
        updateCharacterUi();
    }

    private void showKeyboard(View v) {
        try {
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(v, InputMethodManager.SHOW_IMPLICIT);
        } catch (Exception ignored) { }
    }

    private void hideKeyboard() {
        try {
            View v = getCurrentFocus();
            if (v == null) return;
            InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
        } catch (Exception ignored) { }
    }

    private void startClickAnim(View v) {
        try {
            if (clickAnim != null && v != null) v.startAnimation(clickAnim);
        } catch (Exception ignored) { }
    }

    private void playClick() {
        try {
            if (soundPool != null) soundPool.play(soundClick, 1f, 1f, 0, 0, 1f);
        } catch (Exception ignored) { }
    }

    private void bindClick(View view, Runnable action) {
        if (view == null) return;
        view.setOnClickListener(v -> {
            startClickAnim(v);
            playClick();
            if (action != null) action.run();
        });
    }

    private void showOverlayAnimated(View overlay) {
        if (overlay == null) return;
        overlay.setVisibility(View.VISIBLE);
        overlay.bringToFront();
        overlay.setAlpha(0f);
        overlay.setScaleX(0.96f);
        overlay.setScaleY(0.96f);
        overlay.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(180).start();
    }

    private void hideOverlayAnimated(View overlay) {
        if (overlay == null) return;
        overlay.animate().alpha(0f).scaleX(0.96f).scaleY(0.96f).setDuration(150).withEndAction(() -> {
            overlay.setVisibility(View.GONE);
            overlay.setAlpha(1f);
            overlay.setScaleX(1f);
            overlay.setScaleY(1f);
        }).start();
    }

    private void bringLauncherUiToFront() {
        try {
            if (launcherUiRoot != null) {
                launcherUiRoot.bringToFront();
                launcherUiRoot.requestLayout();
                launcherUiRoot.invalidate();
            }
            if (accountOverlayRoot != null && accountOverlayRoot.getVisibility() == View.VISIBLE) {
                accountOverlayRoot.bringToFront();
                accountOverlayRoot.invalidate();
            }
        } catch (Exception ignored) { }
    }

    private void openUrl(String url) {
        try {
            startActivity(new android.content.Intent(android.content.Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception ignored) { }
    }

    private void saveSelectedCharacter(int idx) {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        sp.edit().putInt(PREF_SELECTED_CHAR, idx).apply();
    }

    private int loadSelectedCharacter() {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        int v = sp.getInt(PREF_SELECTED_CHAR, 1);
        if (v < 1) v = 1;
        if (v > 3) v = 3;
        return v;
    }

    private void ensureSlotSkin(int slot) {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (slot == 1 && !sp.contains(PREF_SLOT_SKIN_1)) sp.edit().putInt(PREF_SLOT_SKIN_1, DEFAULT_LAUNCHER_SKIN).apply();
        if (slot == 2 && !sp.contains(PREF_SLOT_SKIN_2)) sp.edit().putInt(PREF_SLOT_SKIN_2, DEFAULT_LAUNCHER_SKIN).apply();
        if (slot == 3 && !sp.contains(PREF_SLOT_SKIN_3)) sp.edit().putInt(PREF_SLOT_SKIN_3, DEFAULT_LAUNCHER_SKIN).apply();
    }

    private void ensureSlotNick(int slot) {
        String n = safeNick(getSlotNick(slot));
        if (n.isEmpty()) setSlotNick(slot, DEFAULT_NICK);
    }

    private String getSlotNick(int slot) {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (slot == 1) return sp.getString(PREF_SLOT_NICK_1, null);
        if (slot == 2) return sp.getString(PREF_SLOT_NICK_2, null);
        if (slot == 3) return sp.getString(PREF_SLOT_NICK_3, null);
        return null;
    }

    private int getSlotSkin(int slot) {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (slot == 1) return sp.getInt(PREF_SLOT_SKIN_1, DEFAULT_LAUNCHER_SKIN);
        if (slot == 2) return sp.getInt(PREF_SLOT_SKIN_2, DEFAULT_LAUNCHER_SKIN);
        if (slot == 3) return sp.getInt(PREF_SLOT_SKIN_3, DEFAULT_LAUNCHER_SKIN);
        return DEFAULT_LAUNCHER_SKIN;
    }

    private void setSlotSkin(int slot, int skinId) {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (slot == 1) sp.edit().putInt(PREF_SLOT_SKIN_1, skinId).apply();
        if (slot == 2) sp.edit().putInt(PREF_SLOT_SKIN_2, skinId).apply();
        if (slot == 3) sp.edit().putInt(PREF_SLOT_SKIN_3, skinId).apply();
    }

    private void setSlotNick(int slot, String nick) {
        SharedPreferences sp = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (slot == 1) sp.edit().putString(PREF_SLOT_NICK_1, nick).apply();
        if (slot == 2) sp.edit().putString(PREF_SLOT_NICK_2, nick).apply();
        if (slot == 3) sp.edit().putString(PREF_SLOT_NICK_3, nick).apply();
    }

    private void sanitizeDuplicateSlotsOnBoot() {
        String n1 = safeNick(getSlotNick(1));
        String n2 = safeNick(getSlotNick(2));
        String n3 = safeNick(getSlotNick(3));

        HashSet<String> used = new HashSet<>();
        boolean changed = false;

        if (isRealNick(n1)) used.add(n1.toLowerCase(Locale.ROOT));

        if (isRealNick(n2)) {
            String k = n2.toLowerCase(Locale.ROOT);
            if (used.contains(k)) {
                setSlotNick(2, DEFAULT_NICK);
                setSlotSkin(2, DEFAULT_LAUNCHER_SKIN);
                changed = true;
            } else used.add(k);
        }

        if (isRealNick(n3)) {
            String k = n3.toLowerCase(Locale.ROOT);
            if (used.contains(k)) {
                setSlotNick(3, DEFAULT_NICK);
                setSlotSkin(3, DEFAULT_LAUNCHER_SKIN);
                changed = true;
            } else used.add(k);
        }

        if (changed) {
            if (selectedCharacter < 1) selectedCharacter = 1;
            if (selectedCharacter > 3) selectedCharacter = 3;
        }
    }

    private boolean isNickValid(String nick) {
        if (nick == null) return false;
        return NICK_PATTERN.matcher(nick).matches();
    }

    private boolean isRealNick(String nick) {
        nick = safeNick(nick);
        if (nick.isEmpty()) return false;
        if (nick.equals(DEFAULT_NICK)) return false;
        return isNickValid(nick);
    }

    private boolean isNickDuplicateAcrossSlots(String nick, int currentSlot) {
        if (!isRealNick(nick)) return false;

        String k = nick.toLowerCase(Locale.ROOT);

        for (int s = 1; s <= 3; s++) {
            if (s == currentSlot) continue;
            String other = safeNick(getSlotNick(s));
            if (!isRealNick(other)) continue;
            if (other.toLowerCase(Locale.ROOT).equals(k)) return true;
        }
        return false;
    }

    private String safeNick(String s) {
        if (s == null) return "";
        return s.trim();
    }

    private String formatVolleyError(VolleyError e) {
        try {
            if (e == null) return "unknown";
            NetworkResponse nr = e.networkResponse;
            if (nr == null) return e.toString();
            String body = "";
            try {
                if (nr.data != null) body = new String(nr.data, StandardCharsets.UTF_8).trim();
            } catch (Exception ignored) { }
            if (body.length() > 250) body = body.substring(0, 250);
            if (body.isEmpty()) return "HTTP " + nr.statusCode;
            return "HTTP " + nr.statusCode + " " + body;
        } catch (Exception ex) {
            return "unknown";
        }
    }

    private boolean saveNickToIni(String nick) {
        boolean anyOk = false;

        ArrayList<File> targets = new ArrayList<>();

        File base = getExternalFilesDir(null);
        if (base != null) targets.add(new File(new File(base, "SAMP"), "settings.ini"));

        File hard = new File(Environment.getExternalStorageDirectory(),
                "Android/data/" + GAME_PACKAGE_ID + "/files/SAMP/settings.ini");
        targets.add(hard);

        for (File f : targets) {
            try {
                boolean ok = writeNickIni(f, nick);
                if (ok) anyOk = true;
            } catch (Exception e) {
                Log.e(TAG, "saveNickToIni fail path=" + (f != null ? f.getAbsolutePath() : "null"), e);
            }
        }

        return anyOk;
    }

    private boolean writeNickIni(File iniFile, String nick) throws Exception {
        if (iniFile == null) return false;

        File parent = iniFile.getParentFile();
        if (parent != null && !parent.exists()) {
            if (!parent.mkdirs() && !parent.exists()) return false;
        }

        String text = "";
        if (iniFile.exists()) text = readFileUtf8(iniFile);

        String updated = setIniValue(text, "client", "name", nick);

        if (!iniFile.exists()) {
            if (!iniFile.createNewFile()) return false;
        }

        FileOutputStream fos = new FileOutputStream(iniFile, false);
        try {
            byte[] data = updated.getBytes(Charset.forName("UTF-8"));
            fos.write(data);
            fos.flush();
            try { fos.getFD().sync(); } catch (Exception ignored) { }
        } finally {
            try { fos.close(); } catch (Exception ignored) { }
        }

        return true;
    }

    private String readFileUtf8(File f) throws Exception {
        FileInputStream fis = new FileInputStream(f);
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int r;
            while ((r = fis.read(buf)) > 0) bos.write(buf, 0, r);
            return new String(bos.toByteArray(), Charset.forName("UTF-8"));
        } finally {
            try { fis.close(); } catch (Exception ignored) { }
        }
    }

    private String setIniValue(String ini, String section, String key, String value) {
        String[] lines = (ini == null ? "" : ini).replace("\r\n", "\n").replace("\r", "\n").split("\n", -1);

        ArrayList<String> out = new ArrayList<>();
        boolean inTarget = false;
        boolean sectionFound = false;
        boolean keyWritten = false;

        for (String line : lines) {
            String t = line.trim();

            if (t.startsWith("[") && t.endsWith("]") && t.length() >= 3) {
                if (inTarget && !keyWritten) {
                    out.add(key + " = " + value);
                    keyWritten = true;
                }

                String sec = t.substring(1, t.length() - 1).trim();
                inTarget = sec.equalsIgnoreCase(section);
                if (inTarget) sectionFound = true;

                out.add(line);
                continue;
            }

            if (inTarget) {
                if (t.startsWith(";") || t.startsWith("#") || t.isEmpty()) {
                    out.add(line);
                    continue;
                }

                int eq = t.indexOf('=');
                if (eq > 0) {
                    String k = t.substring(0, eq).trim();
                    if (k.equalsIgnoreCase(key)) {
                        out.add(key + " = " + value);
                        keyWritten = true;
                        continue;
                    }
                }
            }

            out.add(line);
        }

        if (sectionFound && !keyWritten) out.add(key + " = " + value);

        if (!sectionFound) {
            if (!out.isEmpty() && !out.get(out.size() - 1).trim().isEmpty()) out.add("");
            out.add("[" + section + "]");
            out.add(key + " = " + value);
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < out.size(); i++) {
            sb.append(out.get(i));
            if (i != out.size() - 1) sb.append("\n");
        }
        return sb.toString();
    }

    private void showLoadingOverlay(boolean show, String title) {
        if (loaderRoot == null) return;
        if (show) {
            if (loaderTitle != null) loaderTitle.setText(title != null ? title : "");
            loaderRoot.setVisibility(View.VISIBLE);
        } else {
            loaderRoot.setVisibility(View.GONE);
        }
    }

    private void showBotOfferOverlay(boolean show, String nick, int slot) {
        if (tgBindOverlay == null) return;

        if (show) {
            pendingBindNick = nick;
            pendingBindSlot = slot;

            if (tgBindTitle != null) tgBindTitle.setText("Привязка аккаунта");
            if (tgBindNickText != null) tgBindNickText.setText(nick != null ? nick : "");
            if (tgBindHint != null) {
                tgBindHint.setText("Чтобы войти в игру, нужно привязать аккаунт к Telegram. Нажмите «Открыть бота» и подтвердите привязку.");
            }

            tgBindOverlay.setVisibility(View.VISIBLE);
            if (tgBindDialog != null) {
                tgBindDialog.setScaleX(0.92f);
                tgBindDialog.setScaleY(0.92f);
                tgBindDialog.setAlpha(0f);
                tgBindDialog.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(160).start();
            }
        } else {
            pendingBindNick = null;
            pendingBindSlot = 1;
            tgBindOverlay.setVisibility(View.GONE);
        }
    }

    private void openTelegramBot(String nick, int slot) {
        String payload = buildBotStartPayload(nick, slot);
        String url = TG_DEEPLINK_BASE + Uri.encode(payload);

        hideBindOverlayOnResume = true;


        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "Не удалось открыть Telegram", Toast.LENGTH_SHORT).show();
        }
    }

    private String buildBotStartPayload(String nick, int slot) {
        String n = sanitizeStartPart(safeNick(nick), 24);

        String androidId = sanitizeStartPart(getDeviceIdSafe(), 20);
        String mm = sanitizeStartPart(safeStr(Build.MANUFACTURER) + "_" + safeStr(Build.MODEL), 18);

        String sdk = sanitizeStartPart(String.valueOf(Build.VERSION.SDK_INT), 3);
        String rel = sanitizeStartPart(safeStr(Build.VERSION.RELEASE), 6);

        int s = Math.max(1, Math.min(3, slot));

        String payload = "bind_s" + s
                + "_" + n
                + "_d" + androidId
                + "_m" + mm
                + "_k" + sdk
                + "_a" + rel;

        if (payload.length() > 64) payload = payload.substring(0, 64);
        return payload;
    }

    private void checkAccessAndStart(String nick, int slot) {
        if (queue == null) {
            queue = Volley.newRequestQueue(this);
        }

        queue.cancelAll(REQ_TAG_ACCESS);

        String dev = getDeviceIdSafe();
        String model = Build.MODEL != null ? Build.MODEL : "";
        String sdk = String.valueOf(Build.VERSION.SDK_INT);

        String url = ACCESS_URL
                + "?nick=" + Uri.encode(nick)
                + "&slot=" + Uri.encode(String.valueOf(slot))
                + "&device=" + Uri.encode(dev)
                + "&model=" + Uri.encode(model)
                + "&sdk=" + Uri.encode(sdk);

        Log.d(TAG, "ACCESS url=" + url);

        JsonObjectRequest req = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    Log.d(TAG, "ACCESS resp=" + response.toString());
                    showLoadingOverlay(false, null);

                    JSONObject r = response.optJSONObject("result");
                    boolean ok = response.optBoolean("ok", false);
                    boolean allowed = response.optBoolean("allowed", false) || response.optBoolean("access", false);

                    String reason = response.optString("reason", "");
                    if (r != null) {
                        ok = response.optBoolean("ok", ok);
                        allowed = r.optBoolean("allowed", allowed) || r.optBoolean("access", allowed);
                        if (TextUtils.isEmpty(reason)) reason = r.optString("reason", "");
                    }

                    if (ok && allowed) {
                        showLoadingOverlay(true, "Подключение…");
                        handler.postDelayed(() -> {
                            connectNow();
                        }, 250);
                        return;
                    }

                    String rr = safeStr(reason).toLowerCase();
                    if (rr.contains("bind") || rr.contains("not_bound") || rr.contains("need")) {
                        showBotOfferOverlay(true, nick, slot);
                        return;
                    }

                    Toast.makeText(this, "У вас нет доступа", Toast.LENGTH_SHORT).show();
                },
                error -> {
                    Log.d(TAG, "ACCESS err=" + formatVolleyError(error));
                    showLoadingOverlay(false, null);
                    Toast.makeText(this, "Ошибка проверки: " + formatVolleyError(error), Toast.LENGTH_SHORT).show();
                });

        req.setTag(REQ_TAG_ACCESS);
        req.setRetryPolicy(new DefaultRetryPolicy(7000, 1, 1.0f));
        queue.add(req);
    }

    private void connectNow() {
        Log.d(TAG, "connectNow slot=" + selectedCharacter + " nick=" + getSlotNick(selectedCharacter));

        // Полностью уходим из UI лаунчера
        if (launcherUiRoot != null) launcherUiRoot.setVisibility(View.GONE);
        if (accountOverlayRoot != null) accountOverlayRoot.setVisibility(View.GONE);
        if (tgBindOverlay != null) tgBindOverlay.setVisibility(View.GONE);

        // Чтобы надпись "Подключение…" не залипала поверх игры
        showLoadingOverlay(false, null);

        try {
            setLauncherModeEnabled(false);
            launcherModeEnabled = false;
        } catch (Exception ignored) {}

        try {
            nativeRequestConnect();
        } catch (Exception ignored) {}
    }

    private String getDeviceIdSafe() {
        String androidId = "";
        try {
            androidId = Settings.Secure.getString(getContentResolver(), Settings.Secure.ANDROID_ID);
        } catch (Exception ignored) {}
        if (TextUtils.isEmpty(androidId)) androidId = "unknown";
        return androidId;
    }

    private String sanitizeStartPart(String s, int maxLen) {
        String v = safeStr(s).trim();
        v = v.replaceAll("[^a-zA-Z0-9_-]", "");
        if (v.length() > maxLen) v = v.substring(0, maxLen);
        if (TextUtils.isEmpty(v)) v = "x";
        return v;
    }

    private String safeStr(String s) {
        return s == null ? "" : s;
    }
}