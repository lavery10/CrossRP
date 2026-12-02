// Echo Cross
// Telegram: @tasjJson
package com.criminal.moscow.core;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.os.Bundle;
import android.os.Vibrator;
import android.util.Base64;
import android.util.Log;
import android.view.Display;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.criminal.launcher.other.CustomNotifiers;
import com.criminal.moscow.databinding.LicenseBinding;
import com.criminal.moscow.gui.LicenseList;
import com.criminal.moscow.gui.mobilemenu.SettingsMenuManager;
import com.google.firebase.crashlytics.FirebaseCrashlytics;
import com.criminal.moscow.R;
import com.criminal.moscow.SnapShot;
import com.criminal.moscow.gui.AdminRecon;
import com.criminal.moscow.gui.ArmyGameManager;
import com.criminal.moscow.gui.AucContainer;
import com.criminal.moscow.gui.AutoShop;
import com.criminal.moscow.gui.Casino;
import com.criminal.moscow.gui.CasinoBaccarat;
import com.criminal.moscow.gui.CasinoDice;
import com.criminal.moscow.gui.Casino_LuckyWheel;
import com.criminal.moscow.gui.DailyReward;
import com.criminal.moscow.gui.FuelStationManager;
import com.criminal.moscow.gui.Furniture_factory;
import com.criminal.moscow.gui.GunShopManager;
import com.criminal.moscow.gui.Menu;
import com.criminal.moscow.gui.MineGame1;
import com.criminal.moscow.gui.MineGame2;
import com.criminal.moscow.gui.MineGame3;
import com.criminal.moscow.gui.Notification;
import com.criminal.moscow.gui.OilFactoryManager;
import com.criminal.moscow.gui.PreDeath;
import com.criminal.moscow.gui.SamwillManager;
import com.criminal.moscow.gui.ShopStoreManager;
import com.criminal.moscow.gui.TechIspect;
import com.criminal.moscow.gui.tab.Tab;
import com.criminal.moscow.gui.util.Utils;
import com.criminal.moscow.gui.PassportOverlay;
import com.criminal.moscow.gui.MvdIdOverlay;
import com.criminal.moscow.gui.StatisticsOverlay;
import com.criminal.moscow.gui.stats.StatisticsView;
import com.criminal.moscow.gui.mobilemenu.PauseManager;
import com.criminal.moscow.gui.family.FamilyMenu;
import com.criminal.moscow.gui.family.FamilyAction;

import com.criminal.moscow.databinding.MedicineGameBinding;
import com.criminal.moscow.databinding.DeathScreenBinding;
import com.criminal.moscow.databinding.CallContactScreenBinding;
import com.criminal.moscow.databinding.IncomingCallBinding;
import com.criminal.moscow.databinding.MinimapScanBinding;

import com.criminal.moscow.gui.medicine_game.MedicineGame;
import com.criminal.moscow.gui.death_screen.DeathScreenManager;
import com.criminal.moscow.gui.tablet.phone.CallContactScreen;
import com.criminal.moscow.gui.tablet.phone.IncomingCallOverlay;
import com.criminal.moscow.gui.tablet.TabletContactsScreen;
import com.criminal.moscow.gui.minimap_scan.MinimapScanGame;

import org.json.JSONObject;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;

public class Samp extends GTASA {

    public static volatile int LOCAL_PLAYER_ID = -1;
    public static volatile int LOCAL_PLAYER_SKIN = -1;
    private static volatile boolean sLauncherModeEnabled = false;

    public static void setLauncherModeEnabled(boolean enabled) {
        sLauncherModeEnabled = enabled;
        try { nativeEnableLauncherMode(enabled ? 1 : 0); } catch (Throwable ignored) { }
    }

    public static boolean isLauncherModeEnabled() {
        return sLauncherModeEnabled;
    }


    private MedicineGame medicineGame = null;
    private MedicineGameBinding medicineBinding = null;
    DialogClientSettings mDialogClientSettings = null;
    SettingsMenuManager mSettings = null;


    private MinimapScanGame minimapScanGame = null;
    private MinimapScanBinding minimapScanBinding = null;

    private DeathScreenBinding deathBinding = null;
    private DeathScreenManager deathManager = null;

    private CallContactScreenBinding callContactBinding = null;
    private CallContactScreen callContactScreen = null;

    private TabletContactsScreen tabletContactsScreen = null;

    private IncomingCallBinding incomingCallBinding = null;
    private IncomingCallOverlay incomingCallOverlay = null;

    public static native void playUrlSound(String url);

    public static native void nativeInitMedicineGame();
    public static native void nativeInitDeathScreen();

    public static native void nativeSendReanimAccept(int patientId);

    public static native void nativeSendLicenseListClose();

    public static native void nativeEnableLauncherMode(int enable);
    public static native void nativeSetLauncherScene(float x, float y, float z, float rot,
                                                     float camX, float camY, float camZ,
                                                     float lookX, float lookY, float lookZ);
    public static native void nativeRequestConnect();
    public native void setCharacterSkin(int skinId);


    native void initSAMP(float fps);
    public native void togglePlayer(int toggle);

    public static WindowManager windowManager = null;
    public static DecimalFormat formatter = null;
    public static SoundPool soundPool = null;
    public static Vibrator vibrator = null;
    public static Samp activity = null;
    public static float maxFps;

    public static volatile boolean IS_LAUNCHER = false;

    private boolean systemsInited = false;

    protected FrameLayout mAndroidUI = null;

    public FrameLayout getAndroidUI() {
        return mAndroidUI;
    }

    public void ensureGameSystems() {
        if (systemsInited) return;
        init();
        nativeInitMedicineGame();
        nativeInitDeathScreen();
        systemsInited = true;
    }

    AutoShop mAutoShop = null;
    FuelStationManager mFuelStationManager = null;
    OilFactoryManager mOilFactoryManager = null;
    SamwillManager mSamwillManager = null;
    ArmyGameManager mArmyGameManager = null;
    ShopStoreManager mShopStoreManager = null;
    GunShopManager mGunShopManager = null;
    Menu mMenu = null;

    public static AdminRecon ADMIN_RECON;
    public static PassportOverlay PASSPORT;
    public static MvdIdOverlay UDO;
    public static StatisticsOverlay STATS;
    public static StatisticsView STATSS;
    public static FamilyMenu FAMILY_MENU;
    public static FamilyAction FAMILY_ACTION;

    private View medBookRoot = null;
    private ConstraintLayout medBookContainer = null;
    private CardView medBookCloseButton = null;
    private TextView medSerial = null;
    private TextView medValidUntil = null;
    private TextView medSurname = null;
    private TextView medName = null;
    private ImageView medSkinImage = null;
    private ImageView medSealImage = null;
    private LicenseBinding licenseBinding = null;
    private LicenseList licenseList = null;

    public static class MedBook {
        public String serial = "";
        public String validUntil = "";
        public String surname = "";
        public String name = "";
        public String skinBase64 = null;
        public String sealDrawableName = null;
        public boolean show = true;
    }

    public static void setLocalPlayerId(int id) {
        LOCAL_PLAYER_ID = id;
    }

    public static int getLocalPlayerId() {
        return LOCAL_PLAYER_ID;
    }

    public static void setLocalPlayerSkin(int skinId) {
        if (skinId < 0 || skinId > 311) {
            Log.w("SAMP", "Игнорирован недопустимый skinId: " + skinId);
            return;
        }
        LOCAL_PLAYER_SKIN = skinId;
        Log.d("SAMP", "Установлен новый скин игрока: " + skinId);
    }

    public static int getLocalPlayerSkin() {
        return LOCAL_PLAYER_SKIN;
    }

    @Override
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        activity = this;
        windowManager = (WindowManager) this.getSystemService(WINDOW_SERVICE);
        mAndroidUI = findViewById(R.id.ui_layout);

        Log.i("java", "calling initSAMP");
        Display display = Samp.windowManager.getDefaultDisplay();
        maxFps = display.getRefreshRate();
        initSAMP(maxFps);

        if (!IS_LAUNCHER) {
            ensureGameSystems();
        }
    }

    void init() {
        DecimalFormatSymbols otherSymbols = new DecimalFormatSymbols(Locale.getDefault());
        otherSymbols.setGroupingSeparator('.');
        formatter = new DecimalFormat("###,###.###", otherSymbols);

        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        soundPool = new SoundPool.Builder().setAudioAttributes(attributes).build();

        new CasinoDice(this);
        new CasinoBaccarat(this);
        new AucContainer(this);
        new DailyReward(this);
        new Tab(this);
        new Casino(this);
        new PreDeath(this);
        new PauseManager(this);
        new MineGame1(this);
        new MineGame2(this);
        new MineGame3(this);
        new Casino_LuckyWheel(this);

        mAutoShop = new AutoShop(this);
        mFuelStationManager = new FuelStationManager(this);
        mOilFactoryManager = new OilFactoryManager(this);
        mArmyGameManager = new ArmyGameManager(this);
        mShopStoreManager = new ShopStoreManager(this);
        mGunShopManager = new GunShopManager(this);
        mSamwillManager = new SamwillManager(this);
        mMenu = new Menu(this);

        mSettings = new SettingsMenuManager(this, null);
        ADMIN_RECON = new AdminRecon(this);
        PASSPORT = new PassportOverlay(this);
        UDO = new MvdIdOverlay(this);
        STATS = new StatisticsOverlay(this);
        new Furniture_factory(this);
        new TechIspect(this);
        new Notification(this);

        vibrator = (Vibrator) this.getSystemService(Context.VIBRATOR_SERVICE);

        FAMILY_MENU = new FamilyMenu(this);
        FAMILY_ACTION = new FamilyAction(this, "Без семьи", 0, 0, 0, LOCAL_PLAYER_ID);

        ViewGroup contentRoot = findViewById(android.R.id.content);

        if (mAndroidUI != null) {
            mAndroidUI.addView(FAMILY_MENU.getRoot());
            mAndroidUI.addView(FAMILY_ACTION.getRoot());

            FAMILY_ACTION.getRoot().setVisibility(View.GONE);
            FAMILY_MENU.getRoot().setVisibility(View.GONE);

            Log.i("java", "FamilyMenu и FamilyAction добавлены в UI");

            try {
                deathBinding = DeathScreenBinding.inflate(getLayoutInflater(), mAndroidUI, false);
                mAndroidUI.addView(deathBinding.getRoot());
                deathManager = new DeathScreenManager(this, deathBinding);
                deathBinding.getRoot().setVisibility(View.GONE);
                Log.i("SAMP", "DeathScreen инициализирован");
            } catch (Throwable t) {
                Log.e("SAMP", "Ошибка при инициализации DeathScreen: " + t.getMessage());
            }

            try {
                ViewGroup parentForContact = contentRoot != null ? contentRoot : mAndroidUI;

                callContactBinding = CallContactScreenBinding.inflate(
                        getLayoutInflater(),
                        parentForContact,
                        false
                );

                parentForContact.addView(callContactBinding.getRoot());
                callContactScreen = new CallContactScreen(this, callContactBinding);
                callContactBinding.getRoot().setVisibility(View.GONE);

                Log.i("SAMP", "CallContactScreen добавлен в UI");
            } catch (Throwable t) {
                Log.e("SAMP", "Ошибка при инициализации CallContactScreen: " + t.getMessage());
            }

            try {
                incomingCallBinding =
                        IncomingCallBinding.inflate(getLayoutInflater(), mAndroidUI, false);
                mAndroidUI.addView(incomingCallBinding.getRoot());
                incomingCallOverlay = new IncomingCallOverlay(this, incomingCallBinding);
                incomingCallBinding.getRoot().setVisibility(View.GONE);

                Log.i("SAMP", "IncomingCallOverlay добавлен в UI");
            } catch (Throwable t) {
                Log.e("SAMP", "Ошибка при инициализации IncomingCallOverlay: " + t.getMessage());
            }

            try {
                initMedBook();
                Log.i("SAMP", "Медкарта инициализирована");
            } catch (Throwable t) {
                Log.e("SAMP", "Ошибка при инициализации медкарты: " + t.getMessage());
            }

        } else {
            Log.e("java", "ui_layout не найден");
        }

        try {
            licenseBinding = LicenseBinding.inflate(getLayoutInflater(), mAndroidUI, false);
            mAndroidUI.addView(licenseBinding.getRoot());
            licenseList = new LicenseList(this, licenseBinding);
            licenseBinding.getRoot().setVisibility(View.GONE);

            Log.i("SAMP", "LicenseList добавлен в UI");
        } catch (Throwable t) {
            Log.e("SAMP", "Ошибка при инициализации LicenseList: " + t.getMessage());
        }

        try {
            tabletContactsScreen = new TabletContactsScreen(this);
            if (contentRoot != null) {
                contentRoot.addView(
                        tabletContactsScreen.getRoot(),
                        new FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                        )
                );
            } else if (mAndroidUI != null) {
                mAndroidUI.addView(tabletContactsScreen.getRoot());
            }
            tabletContactsScreen.getRoot().setVisibility(View.GONE);

            Log.i("SAMP", "TabletContactsScreen добавлен в UI");
        } catch (Throwable t) {
            Log.e("SAMP", "Ошибка при инициализации TabletContactsScreen: " + t.getMessage());
        }
    }

    private void initMedBook() {
        if (mAndroidUI == null) {
            Log.e("SAMP", "initMedBook: mAndroidUI == null");
            return;
        }

        try {
            View root = getLayoutInflater().inflate(R.layout.medicine_osmotr, mAndroidUI, false);
            medBookRoot = root;

            View foundContainer = root.findViewById(getResources().getIdentifier("med_book_container", "id", getPackageName()));
            if (foundContainer instanceof ConstraintLayout) medBookContainer = (ConstraintLayout) foundContainer;

            View cbtn = root.findViewById(getResources().getIdentifier("close_med_book_id", "id", getPackageName()));
            if (cbtn instanceof CardView) medBookCloseButton = (CardView) cbtn;

            View sv = root.findViewById(getResources().getIdentifier("serial_number", "id", getPackageName()));
            if (sv instanceof TextView) medSerial = (TextView) sv;

            View vv = root.findViewById(getResources().getIdentifier("valid_until", "id", getPackageName()));
            if (vv instanceof TextView) medValidUntil = (TextView) vv;

            View sname = root.findViewById(getResources().getIdentifier("surname", "id", getPackageName()));
            if (sname instanceof TextView) medSurname = (TextView) sname;

            View nm = root.findViewById(getResources().getIdentifier("name", "id", getPackageName()));
            if (nm instanceof TextView) medName = (TextView) nm;

            View skin = root.findViewById(getResources().getIdentifier("skin_image", "id", getPackageName()));
            if (skin instanceof ImageView) medSkinImage = (ImageView) skin;

            int sealId = getResources().getIdentifier("med_book_seal", "id", getPackageName());
            if (sealId != 0) {
                View sealView = root.findViewById(sealId);
                if (sealView instanceof ImageView) medSealImage = (ImageView) sealView;
            } else {
                medSealImage = null;
            }

            mAndroidUI.addView(root);
            medBookRoot.setVisibility(View.GONE);

            if (medBookCloseButton != null) {
                medBookCloseButton.setOnClickListener(v -> hideMedBook());
            }

        } catch (Throwable t) {
            Log.e("SAMP", "initMedBook exception: " + t.getMessage());
            medBookRoot = null;
        }
    }

    public static void showMedBookJson(final String json) {
        if (activity == null) {
            Log.e("SAMP", "showMedBookJson: activity == null");
            return;
        }
        activity.runOnUiThread(() -> {
            try {
                JSONObject j = new JSONObject(json);
                MedBook m = new MedBook();
                m.serial = j.optString("serial", "");
                m.validUntil = j.optString("validUntil", "");
                m.surname = j.optString("surname", "");
                m.name = j.optString("name", "");
                m.skinBase64 = j.has("skinBase64") && !j.isNull("skinBase64") ? j.optString("skinBase64", null) : null;
                m.sealDrawableName = j.optString("sealDrawableName", null);
                m.show = j.optBoolean("show", true);

                activity.showMedBook(m);
            } catch (Throwable t) {
                Log.e("SAMP", "showMedBookJson parse error: " + t.getMessage());
            }
        });
    }

    public void showMedBook(final MedBook m) {
        if (medBookRoot == null) {
            Log.e("SAMP", "showMedBook: medBookRoot == null");
            return;
        }

        runOnUiThread(() -> {
            try {
                if (m == null || !m.show) {
                    medBookRoot.setVisibility(View.GONE);
                    return;
                }

                if (medSerial != null) medSerial.setText(m.serial == null || m.serial.isEmpty() ? "№ -----" : m.serial);
                if (medValidUntil != null) medValidUntil.setText(m.validUntil == null || m.validUntil.isEmpty() ? "-" : m.validUntil);
                if (medSurname != null) medSurname.setText(m.surname == null || m.surname.isEmpty() ? "-" : m.surname);
                if (medName != null) medName.setText(m.name == null || m.name.isEmpty() ? "-" : m.name);

                if (medSkinImage != null) {
                    if (m.skinBase64 != null && !m.skinBase64.isEmpty()) {
                        try {
                            byte[] decoded = Base64.decode(m.skinBase64, Base64.DEFAULT);
                            Bitmap bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                            if (bmp != null) {
                                medSkinImage.setImageBitmap(bmp);
                            } else {
                                medSkinImage.setImageDrawable(null);
                            }
                        } catch (Throwable t) {
                            Log.e("SAMP", "showMedBook: failed to decode skinBase64: " + t.getMessage());
                            medSkinImage.setImageDrawable(null);
                        }
                    } else {
                        medSkinImage.setImageDrawable(null);
                    }
                }

                if (m.sealDrawableName != null && !m.sealDrawableName.isEmpty() && medSealImage != null) {
                    int resId = getResources().getIdentifier(m.sealDrawableName, "drawable", getPackageName());
                    if (resId != 0) {
                        medSealImage.setImageResource(resId);
                    }
                }

                medBookRoot.setVisibility(View.VISIBLE);
                if (mAndroidUI != null) {
                    mAndroidUI.bringChildToFront(medBookRoot);
                }
                medBookRoot.bringToFront();
            } catch (Throwable t) {
                Log.e("SAMP", "showMedBook error: " + t.getMessage());
            }
        });
    }

    public void bringUiElementToFront(View view) {
        if (mAndroidUI != null) {
            mAndroidUI.bringChildToFront(view);
        }
    }
    public void showSettings() {
        runOnUiThread(() -> {
            if (mSettings == null || mAndroidUI == null) return;

            setPauseState(false);
            mSettings.show();

            View settingsRoot = mSettings.getRoot();
            if (settingsRoot != null) {
                mAndroidUI.bringChildToFront(settingsRoot);
                settingsRoot.setElevation(100000f);
            }
        });
    }

    public void hideMedBook() {
        if (medBookRoot == null) return;
        runOnUiThread(() -> medBookRoot.setVisibility(View.GONE));
    }

    public static void showLicenseListJson(final String json) {
        if (activity == null || activity.licenseList == null) {
            Log.e("SAMP", "showLicenseListJson: activity or licenseList is null");
            return;
        }

        activity.licenseList.handleJsonUpdate(json);
    }

    public static PassportOverlay getPassportOverlay() {
        return PASSPORT;
    }

    public static MvdIdOverlay getMvdIdOverlay() {
        return UDO;
    }

    public static StatisticsOverlay getStatisticsOverlay() {
        return STATS;
    }

    public void goVibrate(int milliseconds) {
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(milliseconds);
        }
    }

    public void updatePlayerSnapshotSilently() {
        runOnUiThread(() -> {
            try {
                int skinId = getLocalPlayerSkin();
                if (skinId < 0 || skinId > 311) {
                    Log.w("SAMP", "Пропущено обновление снапшота — некорректный skinId: " + skinId);
                    return;
                }
                Log.d("SAMP", "Тихое обновление снапшота для skinId=" + skinId);
                ImageView fake = new ImageView(this);
                SnapShot.enqueuePassportHeadshot(fake, skinId);
            } catch (Throwable t) {
                Log.e("SAMP", "Ошибка при тихом обновлении снапшота: " + t.getMessage());
            }
        });
    }

    public void toggleAutoShop(boolean toggle) {
        runOnUiThread(() -> mAutoShop.ToggleShow(toggle));
    }

    public void updateAutoShop(String name, int price, int count, float maxspeed, float acceleration, int gear) {
        runOnUiThread(() -> mAutoShop.Update(name, price, count, maxspeed, acceleration, gear));
    }

    public void showMenu() {
        runOnUiThread(() -> mMenu.show());
    }

    public void showSamwill() {
        runOnUiThread(() -> mSamwillManager.Show());
    }

    public void ExitGame() {
        FirebaseCrashlytics.getInstance().setCrashlyticsCollectionEnabled(false);
        finishAndRemoveTask();
        System.exit(0);
    }

    public void showOilFactoryGame() {
        runOnUiThread(() -> mOilFactoryManager.Show());
    }

    public void showArmyGame(int quantity) {
        runOnUiThread(() -> mArmyGameManager.Show(quantity));
    }

    public void hideArmyGame() {
        runOnUiThread(() -> mArmyGameManager.HideFull());
    }

    public void toggleShopStoreManager(boolean toggle, int type, int price) {
        runOnUiThread(() -> mShopStoreManager.Toggle(toggle, type, price));
    }

    public void showGunShopManager() {
        runOnUiThread(() -> mGunShopManager.Show());
    }

    public void hideGunShopManager() {
        runOnUiThread(() -> mGunShopManager.Hide());
    }

    public void showFuelStation(int type, int price1, int price2, int price3, int price4, int price5, int maxCount) {
        runOnUiThread(() -> mFuelStationManager.Show(type, price1, price2, price3, price4, price5, maxCount));
    }

    public static Samp getInstance() {
        return activity;
    }

    public void showClientSettings() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (mDialogClientSettings != null) {
                    mDialogClientSettings = null;
                }
                mDialogClientSettings = new DialogClientSettings();
                mDialogClientSettings.show(getSupportFragmentManager(), "test");
            }
        });
    }


    public void setPauseState(boolean paused) {
        runOnUiThread(() -> {
            // ui_layout трогать нельзя: там PauseManager/карта/оверлеи
            if (mAndroidUI != null) {
                mAndroidUI.setVisibility(View.VISIBLE);
            }

            // HUD
            View hud = findViewById(R.id.hud);
            if (hud != null) {
                hud.setVisibility((paused || sLauncherModeEnabled) ? View.GONE : View.VISIBLE);
            }

            // Chat (прячем все возможные контейнеры)
            int[] chatIds = new int[] {
                    R.id.chatLayout,
                    R.id.chat_messages,
                    R.id.chat_input,
            };

            for (int id : chatIds) {
                try {
                    View v = findViewById(id);
                    if (v != null) v.setVisibility(paused ? View.GONE : View.VISIBLE);
                } catch (Throwable ignored) { }
            }
        });
    }

    static void hideBackGroundSplash() {
        TimerTask task = new TimerTask() {
            public void run() {
                activity.runOnUiThread(() -> {
                    ConstraintLayout loadscreen_main_layout = activity.findViewById(R.id.loadscreen_main_layout);
                    Utils.HideLayout(loadscreen_main_layout, true);
                });
            }
        };
        Timer timer = new Timer("Timer");
        timer.schedule(task, 900L);
    }

    public void StartSamp(int inter) {
        activity.runOnUiThread(() -> {
            if (inter != 5) {
                onDestroy();
            }
        });
    }

    public void showFamilyMenu(String name, int money, int reputation) {
        runOnUiThread(() -> {
            updatePlayerSnapshotSilently();

            if (FAMILY_MENU != null) {
                Log.d("SAMP", "Opening Family Menu: " + name + " | " + money + " | rep: " + reputation);
                FAMILY_MENU.setFamilyData(name, money, reputation, getLocalPlayerSkin());
                FAMILY_MENU.showView();
            } else {
                Log.e("SAMP", "FAMILY_MENU is null");
            }
        });
    }

    public void hideFamilyMenu() {
        runOnUiThread(() -> {
            if (FAMILY_MENU != null) {
                FAMILY_MENU.hideViewWithAnim();
                Log.d("SAMP", "Family Menu closed");
            } else {
                Log.e("SAMP", "FAMILY_MENU is null");
            }
        });
    }

    public void showFamilyAction(String name, int reputation, int money, int skinId, int playerId) {
        runOnUiThread(() -> {
            setLocalPlayerSkin(skinId);
            Log.d("SAMP", "showFamilyAction(new): skinId=" + skinId + " playerId=" + playerId);
            updatePlayerSnapshotSilently();

            FAMILY_ACTION = new FamilyAction(this, name, reputation, money, skinId, playerId);
            mAndroidUI.addView(FAMILY_ACTION.getRoot());
            FAMILY_ACTION.showView();
        });
    }

    public void hideFamilyAction() {
        runOnUiThread(() -> {
            if (FAMILY_ACTION != null) {
                FAMILY_ACTION.hideViewWithAnim();
                Log.d("SAMP", "Family Action closed");
            } else {
                Log.e("SAMP", "FAMILY_ACTION is null");
            }
        });
    }

    public static void setLocalPlayerSkinStatic(int skin) {
        LOCAL_PLAYER_SKIN = skin;
    }

    public static void updatePlayerSnapshotSilentlyStatic() {
        SnapShot.updateHeadshotSilently(LOCAL_PLAYER_SKIN);
    }

    public static void showMedicineGame() {
        if (activity == null) {
            Log.e("SAMP", "showMedicineGame: activity == null");
            return;
        }

        activity.runOnUiThread(() -> {
            try {
                if (activity.mAndroidUI == null) {
                    Log.e("SAMP", "showMedicineGame: mAndroidUI == null");
                    return;
                }

                if (activity.medicineGame != null) {
                    Log.d("SAMP", "showMedicineGame: already opened");
                    return;
                }

                MedicineGameBinding binding =
                        MedicineGameBinding.inflate(activity.getLayoutInflater(), activity.mAndroidUI, false);

                activity.mAndroidUI.addView(binding.getRoot());
                binding.getRoot().setVisibility(View.VISIBLE);

                activity.medicineBinding = binding;
                activity.medicineGame = new MedicineGame(activity, binding);

                Log.d("SAMP", "MedicineGame shown");
            } catch (Throwable t) {
                Log.e("SAMP", "Error in showMedicineGame: " + t.getMessage());
            }
        });
    }

    public static void hideMedicineGame() {
        if (activity == null) return;

        activity.runOnUiThread(() -> {
            try {
                if (activity.medicineGame != null) {
                    activity.medicineGame.destroy();
                    activity.medicineGame = null;
                }

                if (activity.medicineBinding != null) {
                    if (activity.mAndroidUI != null) {
                        activity.mAndroidUI.removeView(activity.medicineBinding.getRoot());
                    }
                    activity.medicineBinding = null;
                }

                Log.d("SAMP", "MedicineGame hidden");
            } catch (Throwable t) {
                Log.e("SAMP", "Error in hideMedicineGame: " + t.getMessage());
            }
        });
    }

    public static void showMinimapScanGame() {
        if (activity == null) {
            Log.e("SAMP", "showMinimapScanGame: activity == null");
            return;
        }

        activity.runOnUiThread(() -> {
            try {
                if (activity.mAndroidUI == null) {
                    Log.e("SAMP", "showMinimapScanGame: mAndroidUI == null");
                    return;
                }

                if (activity.minimapScanGame != null) {
                    Log.d("SAMP", "showMinimapScanGame: already opened");
                    return;
                }

                MinimapScanBinding binding =
                        MinimapScanBinding.inflate(activity.getLayoutInflater(), activity.mAndroidUI, false);

                activity.mAndroidUI.addView(binding.getRoot());
                binding.getRoot().setVisibility(View.VISIBLE);

                activity.minimapScanBinding = binding;
                activity.minimapScanGame = new MinimapScanGame(activity, binding);

                Log.d("SAMP", "MinimapScanGame shown");
            } catch (Throwable t) {
                Log.e("SAMP", "Error in showMinimapScanGame: " + t.getMessage());
            }
        });
    }

    public static void hideMinimapScanGame() {
        if (activity == null) return;

        activity.runOnUiThread(() -> {
            try {
                if (activity.minimapScanGame != null) {
                    activity.minimapScanGame.destroy();
                    activity.minimapScanGame = null;
                }

                if (activity.minimapScanBinding != null) {
                    if (activity.mAndroidUI != null) {
                        activity.mAndroidUI.removeView(activity.minimapScanBinding.getRoot());
                    }
                    activity.minimapScanBinding = null;
                }

                Log.d("SAMP", "MinimapScanGame hidden");
            } catch (Throwable t) {
                Log.e("SAMP", "Error in hideMinimapScanGame: " + t.getMessage());
            }
        });
    }

    public static void showReanimPrompt(final int patientId) {
        if (activity == null) {
            Log.e("SAMP", "showReanimPrompt: activity == null");
            return;
        }

        activity.runOnUiThread(() -> {
            try {
                final String msg = "Пациент рядом. Нажмите на уведомление, чтобы начать реанимацию.";

                CustomNotifiers.showWithAction(
                        activity,
                        msg,
                        () -> {
                            Log.d("SAMP", "ReanimPrompt click → nativeSendReanimAccept(" + patientId + ")");
                            nativeSendReanimAccept(patientId);
                        }
                );

            } catch (Throwable t) {
                Log.e("SAMP", "Error in showReanimPrompt: " + t.getMessage());
            }
        });
    }

    public static void showDeathScreen(final int seconds,
                                       final boolean hasVip,
                                       final String killerName,
                                       final int killerId,
                                       final int weaponId) {
        if (activity == null) {
            Log.e("SAMP", "showDeathScreen: activity == null");
            return;
        }

        activity.runOnUiThread(() -> {
            if (activity.deathManager == null || activity.deathBinding == null) {
                Log.e("SAMP", "showDeathScreen: deathManager или deathBinding == null");
                return;
            }

            View hud = activity.findViewById(R.id.hud);
            if (hud != null) {
                hud.setVisibility(View.GONE);
            }

            if (activity.mAndroidUI != null) {
                activity.mAndroidUI.bringChildToFront(activity.deathBinding.getRoot());
            }
            activity.deathBinding.getRoot().bringToFront();

            activity.deathManager.show(seconds, hasVip, killerName, killerId, weaponId);
            Log.d("SAMP", "DeathScreen shown: " + seconds +
                    "s, vip=" + hasVip + ", killer=" + killerName +
                    ", id=" + killerId + ", weapon=" + weaponId);
        });
    }

    public static void showDeathScreen(final int seconds,
                                       final boolean hasVip,
                                       final String killerName) {
        showDeathScreen(seconds, hasVip, killerName, -1, 0);
    }

    public static void showDeathScreen() {
        showDeathScreen(30, false, null, -1, 0);
    }

    public static void hideDeathScreen() {
        if (activity == null) return;

        activity.runOnUiThread(() -> {
            if (activity.deathManager != null) {
                activity.deathManager.hide();
                Log.d("SAMP", "DeathScreen hidden");
            } else {
                Log.e("SAMP", "hideDeathScreen: deathManager == null");
            }

            View hud = activity.findViewById(R.id.hud);
            if (hud != null) {
                hud.setVisibility(View.VISIBLE);
            }
        });
    }

    public void showCallContact(final String name,
                                final String number,
                                final int playerId) {
        if (callContactScreen == null || callContactBinding == null) {
            Log.e("SAMP", "showCallContact: callContactScreen или binding == null");
            return;
        }

        runOnUiThread(() -> {
            try {
                View root = callContactBinding.getRoot();
                root.setVisibility(View.VISIBLE);

                View parent = (View) root.getParent();
                if (parent instanceof ViewGroup) {
                    ((ViewGroup) parent).bringChildToFront(root);
                }

                root.bringToFront();
                root.setElevation(30000f);
                root.setTranslationZ(30000f);
                root.requestLayout();
                root.invalidate();

                callContactScreen.show(name, number, playerId);

                Log.d("SAMP", "CallContactScreen shown for playerId=" + playerId);
            } catch (Throwable t) {
                Log.e("SAMP", "showCallContact error: " + t.getMessage());
            }
        });
    }

    public void hideCallContact() {
        if (callContactScreen == null || callContactBinding == null) {
            return;
        }
        runOnUiThread(() -> {
            try {
                callContactScreen.hide();
                Log.d("SAMP", "CallContactScreen hidden");
            } catch (Throwable t) {
                Log.e("SAMP", "hideCallContact error: " + t.getMessage());
            }
        });
    }

    public static void showCallContactStatic(final String name,
                                             final String number,
                                             final int playerId) {
        if (activity == null) {
            Log.e("SAMP", "showCallContactStatic: activity == null");
            return;
        }
        activity.showCallContact(name, number, playerId);
    }

    public static void hideCallContactStatic() {
        if (activity == null) return;
        activity.hideCallContact();
    }

    public void showTabletContacts() {
        if (tabletContactsScreen == null) {
            Log.e("SAMP", "showTabletContacts: tabletContactsScreen == null");
            return;
        }

        runOnUiThread(() -> {
            try {
                View root = tabletContactsScreen.getRoot();
                root.setVisibility(View.VISIBLE);

                ViewGroup contentRoot = findViewById(android.R.id.content);
                if (contentRoot != null) {
                    contentRoot.bringChildToFront(root);
                }

                root.bringToFront();
                root.setElevation(20000f);
                root.setTranslationZ(20000f);
                root.requestLayout();
                root.invalidate();

                Log.d("SAMP", "TabletContactsScreen shown");
            } catch (Throwable t) {
                Log.e("SAMP", "showTabletContacts error: " + t.getMessage());
            }
        });
    }

    public void hideTabletContacts() {
        if (tabletContactsScreen == null) {
            return;
        }

        runOnUiThread(() -> {
            try {
                tabletContactsScreen.getRoot().setVisibility(View.GONE);
                Log.d("SAMP", "TabletContactsScreen hidden");
            } catch (Throwable t) {
                Log.e("SAMP", "hideTabletContacts error: " + t.getMessage());
            }
        });
    }

    public static void showTabletContactsStatic() {
        if (activity == null) {
            Log.e("SAMP", "showTabletContactsStatic: activity == null");
            return;
        }
        activity.showTabletContacts();
    }

    public static void hideTabletContactsStatic() {
        if (activity == null) return;
        activity.hideTabletContacts();
    }

    public static void onTabletContactResolvedStatic(
            final String number,
            final String name,
            final boolean exists,
            final int ownerId
    ) {
        if (activity == null) {
            Log.e("SAMP", "onTabletContactResolvedStatic: activity == null");
            return;
        }
        if (activity.tabletContactsScreen == null) {
            Log.e("SAMP", "onTabletContactResolvedStatic: tabletContactsScreen == null");
            return;
        }

        activity.runOnUiThread(() -> {
            try {
                activity.tabletContactsScreen.onContactResolvedFromServer(
                        number,
                        name,
                        exists,
                        ownerId
                );
            } catch (Throwable t) {
                Log.e("SAMP", "onTabletContactResolvedStatic error: " + t.getMessage());
            }
        });
    }

    public void showIncomingCall(final String name,
                                 final int playerId,
                                 final boolean incoming) {
        if (incomingCallOverlay == null || incomingCallBinding == null) {
            Log.e("SAMP", "showIncomingCall: incomingCallOverlay или binding == null");
            return;
        }

        runOnUiThread(() -> {
            try {
                if (mAndroidUI != null) {
                    mAndroidUI.bringChildToFront(incomingCallBinding.getRoot());
                }
                incomingCallBinding.getRoot().bringToFront();
                incomingCallOverlay.show(playerId, name != null ? name : "", incoming);
                Log.d("SAMP", "IncomingCallOverlay shown for playerId=" + playerId);
            } catch (Throwable t) {
                Log.e("SAMP", "showIncomingCall error: " + t.getMessage());
            }
        });
    }

    public void hideIncomingCall() {
        if (incomingCallOverlay == null || incomingCallBinding == null) {
            return;
        }
        runOnUiThread(() -> {
            try {
                incomingCallOverlay.hide();
                Log.d("SAMP", "IncomingCallOverlay hidden");
            } catch (Throwable t) {
                Log.e("SAMP", "hideIncomingCall error: " + t.getMessage());
            }
        });
    }

    public static void showIncomingCallStatic(final String name,
                                              final int playerId,
                                              final boolean incoming) {
        if (activity == null) {
            Log.e("SAMP", "showIncomingCallStatic: activity == null");
            return;
        }
        activity.showIncomingCall(name, playerId, incoming);
    }

    public static void onIncomingCallConnectedStatic(final int playerId) {
        if (activity == null) {
            Log.e("SAMP", "onIncomingCallConnectedStatic: activity == null");
            return;
        }

        activity.runOnUiThread(() -> {
            try {
                if (activity.incomingCallOverlay != null && activity.incomingCallBinding != null) {
                    activity.incomingCallOverlay.onCallConnectedFromServer();
                }
                if (activity.callContactScreen != null && activity.callContactBinding != null) {
                    activity.callContactScreen.onCallConnectedFromServer();
                }

                Log.d("SAMP", "Call connected (playerId=" + playerId + ")");
            } catch (Throwable t) {
                Log.e("SAMP", "onIncomingCallConnectedStatic error: " + t.getMessage());
            }
        });
    }

    public static void hideIncomingCallStatic() {
        if (activity == null) {
            Log.e("SAMP", "hideIncomingCallStatic: activity == null");
            return;
        }
        activity.hideIncomingCall();
    }

    public static void renderMedBookSkin(final int skinId) {
        if (activity == null) {
            Log.e("SAMP", "renderMedBookSkin: activity == null");
            return;
        }

        activity.runOnUiThread(() -> {
            Log.d("SAMP", "renderMedBookSkin: Got skinId=" + skinId);
            if (activity.medSkinImage != null) {
                SnapShot.enqueuePassportHeadshot(activity.medSkinImage, skinId);
                Log.d("SAMP", "renderMedBookSkin: Requesting new headshot for skinId=" + skinId);
            } else {
                Log.w("SAMP", "renderMedBookSkin: medSkinImage is null");
            }
        });
    }
}