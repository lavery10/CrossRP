package com.criminal.moscow.gui.stats;

import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.coordinatorlayout.widget.DirectedAcyclicGraph;

import com.criminal.moscow.R;
import com.criminal.moscow.SnapShot;
import com.criminal.moscow.gui.models.DataDialogMenu;

import org.json.JSONObject;

import java.util.ArrayList;

public class StatisticsView {

    private static final String TAG = "AXL/STATISTICS";

    static {
        try { System.loadLibrary("samp"); } catch (Throwable t) { Log.e(TAG, "loadLibrary fail", t); }
    }

    private final ArrayList<DataDialogMenu> dataDialogMenuArrayList = new ArrayList<>();

    public static native void sendRPC(int type, byte[] str, int action);
    public static native void init(StatisticsView thiz);

    private final View root;

    private LinearLayout statisticExitBtn;

    private ImageView invBtn;

    private ImageView topUpBtn, exchangeBtn;

    // Header
    private TextView userLevel, currentExp, maxExp, username;

    // Wallet
    private TextView moneyCount, rcCount;

    // Finance
    private TextView wallet_balance, bank_balance, tablet_balance, tablet_number;

    // Property
    private TextView first_house, second_house, first_apartment, second_apartment,
            first_business, second_business;

    // Law
    private ImageView star1, star2, star3, star4, star5, star6;
    private TextView law_abiding_level, narco_level, warnings;

    // Job
    private TextView org_name, rank, work;

    // Family
    private TextView married_on, slots, empty_slots;

    // Materials
    private TextView metal, ammo, narco;

    // Right side
    private ImageView invSkinImg;
    private LinearLayout premium_need_buy_container;
    private ImageView buy_vip_button;

    // VIP badge (new)
    private TextView vipText;      // R.id.vip_text
    private ImageView vipCrown;    // R.id.vip_crown

    private volatile String lastJson = "";
    public native void clickButton(int buttonId);

    public StatisticsView(View root) {
        this.root = root;
        init(this);

        // bind
        statisticExitBtn = root.findViewById(R.id.statisticExitBtn);
        topUpBtn = root.findViewById(R.id.topUpBtn);
        exchangeBtn = root.findViewById(R.id.exchangeBtn);

        userLevel = root.findViewById(R.id.userLevel);
        currentExp = root.findViewById(R.id.currentExp);
        maxExp = root.findViewById(R.id.maxExp);
        username = root.findViewById(R.id.username);

        moneyCount = root.findViewById(R.id.moneyCount);
        rcCount = root.findViewById(R.id.rcCount);

        wallet_balance = root.findViewById(R.id.wallet_balance);
        bank_balance = root.findViewById(R.id.bank_balance);
        tablet_balance = root.findViewById(R.id.tablet_balance);
        tablet_number  = root.findViewById(R.id.tablet_number);

        first_house = root.findViewById(R.id.first_house);
        second_house = root.findViewById(R.id.second_house);
        first_apartment = root.findViewById(R.id.first_apartment);
        second_apartment = root.findViewById(R.id.second_apartment);
        first_business = root.findViewById(R.id.first_business);
        second_business = root.findViewById(R.id.second_business);

        star1 = root.findViewById(R.id.first_star);
        star2 = root.findViewById(R.id.second_star);
        star3 = root.findViewById(R.id.three_star);
        star4 = root.findViewById(R.id.four_star);
        star5 = root.findViewById(R.id.five_star);
        star6 = root.findViewById(R.id.six_star);
        law_abiding_level = root.findViewById(R.id.law_abiding_level);
        narco_level = root.findViewById(R.id.narco_level);
        warnings = root.findViewById(R.id.warnings);

        org_name = root.findViewById(R.id.org_name);
        rank = root.findViewById(R.id.rank);
        work = root.findViewById(R.id.work);

        married_on = root.findViewById(R.id.married_on);
        slots = root.findViewById(R.id.slots);
        empty_slots = root.findViewById(R.id.empty_slots);

        metal = root.findViewById(R.id.metal);
        ammo = root.findViewById(R.id.ammo);
        narco = root.findViewById(R.id.narco);

        invSkinImg = root.findViewById(R.id.invSkinImg);
        premium_need_buy_container = root.findViewById(R.id.premium_need_buy_container);
        buy_vip_button = root.findViewById(R.id.buy_vip_button);

        // VIP views
        vipText = root.findViewById(R.id.vip_text);
        vipCrown = root.findViewById(R.id.vip_crown);

        if (statisticExitBtn != null) {
            statisticExitBtn.setOnClickListener(v -> hide());
        }

        hide();
    }

    public void show() {
        if (root == null) return;
        root.post(() -> {
            root.setVisibility(View.VISIBLE);
            if (lastJson != null && !lastJson.isEmpty()) {
                try { applyJson(lastJson); } catch (Throwable t) { Log.e(TAG, "applyJson on show failed", t); }
            }
            Log.i(TAG, "show()");
        });
    }

    public void hide() {
        if (root == null) return;
        root.post(() -> {
            root.setVisibility(View.GONE);
            Log.i(TAG, "hide()");
        });
    }

    public void updateJson(String json) {
        lastJson = (json == null) ? "" : json;
        Log.i(TAG, "updateJson len=" + lastJson.length());
        if (root == null) return;
        root.post(() -> {
            try {
                applyJson(lastJson);
                Log.i(TAG, "updateJson applied");
            } catch (Throwable t) {
                Log.e(TAG, "updateJson parse/apply failed. json='" + lastJson + "'", t);
            }
        });
    }

    private void setMenu() {
        this.dataDialogMenuArrayList.clear();
        this.dataDialogMenuArrayList.add(new DataDialogMenu(1,  R.drawable.ingame_menu_item_char, R.drawable.ingame_menu_item_bg, "Персонаж", "1"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(2,  R.drawable.ingame_menu2_item_tablet, R.drawable.ingame_menu_item_bg, "Планшет", "2"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(3,  R.drawable.ingame_menu_item_inv, R.drawable.ingame_menu_item_bg, "Инвентарь", "3"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(4,  R.drawable.ingame_menu_item_frac, R.drawable.ingame_menu_item_bg, "Организация", "4"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(5,  R.drawable.ingame_menu_item_family, R.drawable.ingame_menu_item_bg, "Семья",  "5"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(6,  R.drawable.ingame_menu_item_home, R.drawable.ingame_menu_item_bg, "Жилье", "6"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(7,  R.drawable.ingame_menu_item_car, R.drawable.ingame_menu_item_bg, "Личный транспорт", "7"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(8,  R.drawable.ingame_menu_item_report, R.drawable.ingame_menu_item_bg, "Репорт", "8"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(9,  R.drawable.ingame_menu_item_donate, R.drawable.ingame_menu_item_donate_bg, "Магазин", "9"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(10, R.drawable.ingame_menu_item_daily_rewards, R.drawable.ingame_menu_item_bg, "Ежед.Награды", "10"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(11, R.drawable.ingame_menu_item_anim, R.drawable.ingame_menu_item_bg, "Анимации", "11"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(12, R.drawable.ingame_menu_item_players, R.drawable.ingame_menu_item_bg, "Список Игроков", "12"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(13, R.drawable.ingame_menu_item_settings, R.drawable.ingame_menu_item_bg, "Настройки", "13"));
        this.dataDialogMenuArrayList.add(new DataDialogMenu(14, R.drawable.ingame_menu_item_binder, R.drawable.ingame_menu_item_bg,  "Биндер", "14"));
    }


    private void applyJson(String json) throws Exception {
        if (json == null || json.isEmpty()) return;

        JSONObject o = new JSONObject(json);

        setText(username, o.optString("username", ""));
        setText(userLevel, String.valueOf(o.optInt("level", 0)));
        setText(currentExp, String.valueOf(o.optInt("exp_current", 0)));
        setText(maxExp, " / " + o.optInt("exp_max", 0) + " exp");

        setText(moneyCount, o.optString("money_short", o.optString("money", "0")));
        setText(rcCount, o.has("rc") ? (o.optInt("rc") + " RC") : "0 RC");

        setText(wallet_balance, o.optString("money", "0 ₽"));
        setText(bank_balance,  o.optString("bank",  "0 ₽"));
        setText(tablet_balance, o.optString("tablet_balance", "0 ₽"));
        setText(tablet_number,  o.optString("tablet_number",  "000 000"));

        setText(first_house,       o.optString("first_house", "нет"));
        setText(second_house,      o.optString("second_house", "нет"));
        setText(first_apartment,   o.optString("first_apartment", "нет"));
        setText(second_apartment,  o.optString("second_apartment", "нет"));
        setText(first_business,    o.optString("first_business", "нет"));
        setText(second_business,   o.optString("second_business", "нет"));

        int wanted = o.optInt("wanted", 0);
        setWantedStars(wanted);
        setText(law_abiding_level, o.optString("law_abiding", "0 из 5"));
        setText(narco_level,       o.optString("narco", o.optString("narco_level", "0")));
        setText(warnings,          o.optString("warnings", "0 из 3"));

        setText(org_name, o.optString("org_name", "нет"));
        setText(rank,     o.optString("rank", "нет"));
        setText(work,     o.optString("work", "нет"));

        String spouse = o.optString("married_on", "");
        setText(married_on, (spouse == null || spouse.isEmpty() || "-".equals(spouse)) ? "нет" : spouse);
        setText(slots,       String.valueOf(o.optInt("slots", 0)));
        setText(empty_slots, String.valueOf(o.optInt("empty_slots", 0)));

        setText(metal, o.optString("metal", "0"));
        setText(ammo,  o.optString("ammo",  "0"));
        String narcoItems = o.optString("narco_items",
                o.optString("narco_materials", o.optString("narco", "0")));
        setText(narco, narcoItems);

        // ===== VIP BADGE =====
        int vipRank = o.optInt("vip_rank", o.optInt("pDonateRank", 0));
        String vipName;
        switch (vipRank) {
            case 1: vipName = "Bronze VIP"; break;
            case 2: vipName = "Silver VIP"; break;
            case 3: vipName = "Gold VIP"; break;
            default: vipName = "Купить VIP"; break;
        }
        applyVipBadge(vipRank, vipName);

        // ===== Snapshot =====
        int skinId = o.optInt("skin_id", -1);
        if (skinId >= 0 && invSkinImg != null) {
            SnapShot.markNeedsFlip(invSkinImg);
            float zoom  = 0.955f;
            float dist  = 6f;
            float yaw   = 0f;
            float pitch = -2f;
            SnapShot.enqueuePed(invSkinImg, skinId, zoom, dist, yaw, pitch, 0f, 0f, 0f);
        }
    }

    private void applyVipBadge(int vipRank, String title) {
        if (premium_need_buy_container == null) return;

        // Текст
        if (vipText != null) {
            vipText.setText(title != null ? title : "Купить VIP");
            // цвет текста под статус
            switch (vipRank) {
                case 1: // Bronze
                    vipText.setTextColor(0xFFFFD1A7); // мягкая бронза
                    break;
                case 2: // Silver
                    vipText.setTextColor(0xFFE6F2FF); // светло-серебристый
                    break;
                case 3: // Gold
                    vipText.setTextColor(0xFFFFF4C5); // тёплое золото
                    break;
                default: // no VIP
                    vipText.setTextColor(0xFFCECECE);
                    break;
            }
        }

        // Иконка
        if (vipCrown != null) {
            switch (vipRank) {
                case 1:
                    vipCrown.setImageResource(R.drawable.statistic_white_crown_ic);
                    break;
                case 2:
                    vipCrown.setImageResource(R.drawable.ic_vip_crown_silver);
                    break;
                case 3:
                    vipCrown.setImageResource(R.drawable.ic_vip_crown_gold);
                    break;
                default:
                    vipCrown.setImageResource(R.drawable.statistic_white_crown_ic);
                    break;
            }
            vipCrown.setAlpha(1f);
        }

        // Фон/градиент контейнера
        switch (vipRank) {
            case 1:
                premium_need_buy_container.setBackgroundResource(R.drawable.statistic_vip_bronze_bg);
                break;
            case 2:
                premium_need_buy_container.setBackgroundResource(R.drawable.statistic_vip_silver_bg);
                break;
            case 3:
                premium_need_buy_container.setBackgroundResource(R.drawable.statistic_vip_gold_bg);
                break;
            default:
                premium_need_buy_container.setBackgroundResource(R.drawable.statistic_premium_blur_bg);
                break;
        }

        // лёгкая анимация появления/перекраски
        premium_need_buy_container.animate().alpha(1f).setDuration(180).start();
    }

    private void setText(TextView tv, CharSequence txt) {
        if (tv != null) tv.setText(txt == null ? "" : txt);
    }

    private void setWantedStars(int stars) {
        stars = Math.max(0, Math.min(6, stars));
        ImageView[] arr = new ImageView[]{star1, star2, star3, star4, star5, star6};
        for (int i = 0; i < arr.length; i++) {
            ImageView v = arr[i];
            if (v == null) continue;
            v.setImageResource(i < stars ? R.drawable.statistic_enabled_star
                    : R.drawable.statistic_disabled_star);
        }
    }

    public void setOnExitClick(Runnable r) {
        if (statisticExitBtn != null && r != null) {
            statisticExitBtn.setOnClickListener(v -> r.run());
        }
    }

    public View getRoot() { return root; }
}
