// Echo Cross
// Telegram: @tasjJson
package com.criminal.launcher.activity;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.criminal.moscow.R;
import com.triggertrap.seekarc.SeekArc;

public class SplashActivity extends AppCompatActivity {

    private String[] permissionList;
    {
        String[] strArr = new String[2];
        strArr[0] = Build.VERSION.SDK_INT >= 33 ? "android.permission.POST_NOTIFICATIONS" : "";
        strArr[1] = "android.permission.RECORD_AUDIO";
        this.permissionList = strArr;
    }

    private SeekArc progress;
    private TextView TextProgress;
    private int progresss = 0;

    private Dialog noCacheDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        progress = findViewById(R.id.progress);
        TextProgress = findViewById(R.id.text_progress);

        checkPermissions();
    }

    @Override
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 228) {
            startProgress();
        }
    }

    private void startProgress() {
        new CountDownTimer(3000, 30) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (progresss <= 100) {
                    progress.setProgress(progresss);
                    TextProgress.setText(progresss + "%");
                    progresss++;
                }
            }

            @Override
            public void onFinish() {
                routeAfterSplash();
            }
        }.start();
    }

    private void routeAfterSplash() {
        if (!isGameCachePresent()) {
            showNoCacheDialog();
            return;
        }
        StartLauncher();
    }

    private void StartLauncher() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void openCacheLoader() {
        Intent i = new Intent();
        i.setClassName(this, "com.criminal.launcher.activity.LoaderActivity");
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        startActivity(i);
        finish();
    }

    private void showNoCacheDialog() {
        if (isFinishing()) return;
        if (noCacheDialog != null && noCacheDialog.isShowing()) return;

        Dialog d = new Dialog(this);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        d.setContentView(R.layout.custum_dialog);
        d.setCancelable(false);

        Window w = d.getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        }

        TextView title = d.findViewById(R.id.dialog_title);
        TextView msg = d.findViewById(R.id.dialog_message);
        TextView btnText = d.findViewById(R.id.btn_update_text);

        View btn = d.findViewById(R.id.btn_update);
        View container = d.findViewById(R.id.waysContainer);
        View content = d.findViewById(android.R.id.content);

        if (title != null) title.setText("КЕШ НЕ НАЙДЕН");
        if (msg != null) msg.setText("Кеш игры не найден. Скачай и распакуй кеш, иначе игра будет вылетать. Нажми кнопку ниже, чтобы начать загрузку.");
        if (btnText != null) btnText.setText("СКАЧАТЬ");

        if (container != null) container.setClickable(true);
        if (content != null) {
            content.setClickable(true);
            content.setOnClickListener(v -> {
                try { d.dismiss(); } catch (Throwable ignored) { }
                finish();
            });
        }

        if (btn != null) {
            btn.setOnClickListener(v -> {
                try { d.dismiss(); } catch (Throwable ignored) { }
                openCacheLoader();
            });
        }

        noCacheDialog = d;
        d.show();
    }

    @Override
    public void onBackPressed() {
        if (noCacheDialog != null && noCacheDialog.isShowing()) {
            try { noCacheDialog.dismiss(); } catch (Throwable ignored) { }
            finish();
            return;
        }
        super.onBackPressed();
    }

    private boolean isGameCachePresent() {
        File base = getExternalFilesDir(null);
        File files = base != null ? base : new File(Environment.getExternalStorageDirectory(),
                "Android/data/" + getPackageName() + "/files");

        File models = new File(files, "models");
        File data = new File(files, "data");
        File texdb = new File(files, "texdb");
        File samp = new File(files, "SAMP");
        File cache = new File(files, "cache");

        boolean m = dirNonEmpty(models);
        boolean d = dirNonEmpty(data);
        boolean t = dirNonEmpty(texdb);
        boolean s = dirNonEmpty(samp);
        boolean c = dirNonEmpty(cache);

        if ((m && d) || (t && d)) return true;
        if (c && (m || d || t)) return true;
        if (s && (m || d)) return true;

        File alt = new File(Environment.getExternalStorageDirectory(), "gta_sa");
        if (dirNonEmpty(alt)) return true;

        return false;
    }

    private boolean dirNonEmpty(File f) {
        try {
            if (f == null) return false;
            if (!f.exists()) return false;
            if (f.isFile()) return f.length() > 1024;
            String[] list = f.list();
            return list != null && list.length > 0;
        } catch (Throwable t) {
            return false;
        }
    }

    private void checkPermissions() {
        List<String> arrayList = new ArrayList<>();
        for (String str : this.permissionList) {
            if (!(str.length() == 0 || ContextCompat.checkSelfPermission(this, str) == 0)) {
                arrayList.add(str);
            }
        }
        Collection<String> collection = arrayList;
        if (!collection.isEmpty()) {
            ActivityCompat.requestPermissions(this, collection.toArray(new String[0]), 228);
        } else {
            startProgress();
        }
    }

    public static boolean isOnline(Context context) {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm.getActiveNetworkInfo();
        return netInfo != null && netInfo.isConnectedOrConnecting();
    }
}
