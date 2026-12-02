package com.criminal.launcher.api;

import android.app.Activity;
import android.content.Context;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.os.StatFs;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class DeviceCheck {

    private static final String TAG = "DeviceCheck";

    // Добавляем nickname в параметры метода
    public static void checkDevice(final Context context, final String nickname, final Runnable onSuccess, final Runnable onBlocked) {
        new Thread(() -> {
            try {
                JSONObject json = new JSONObject();
                json.put("nickname", nickname); // <-- добавляем ник
                json.put("android_id", Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID));
                json.put("device_model", Build.MODEL);
                json.put("device_manufacturer", Build.MANUFACTURER);
                json.put("device_product", Build.PRODUCT);
                json.put("android_version", Build.VERSION.RELEASE);

                StatFs statFs = new StatFs(Environment.getDataDirectory().getPath());
                long totalBytes = (long) statFs.getBlockSizeLong() * statFs.getBlockCountLong();
                long totalMB = totalBytes / (1024 * 1024);
                json.put("device_storage_mb", totalMB);

                URL ipApi = new URL("http://ip-api.com/json");
                HttpURLConnection ipConn = (HttpURLConnection) ipApi.openConnection();
                ipConn.setRequestMethod("GET");

                InputStream ipIs = ipConn.getInputStream();
                byte[] ipBuffer = new byte[2048];
                int ipRead = ipIs.read(ipBuffer);
                String ipJsonStr = new String(ipBuffer, 0, ipRead, "UTF-8");
                ipIs.close();
                ipConn.disconnect();

                JSONObject ipData = new JSONObject(ipJsonStr);
                String ip = ipData.optString("query", "unknown");
                String city = ipData.optString("city", "");
                String region = ipData.optString("regionName", "");
                String country = ipData.optString("country", "");

                json.put("ip_address", ip);
                json.put("location", city + ", " + region + ", " + country);

                URL url = new URL("https://files.empiremobile.online/api/bot/user_info.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);

                OutputStream os = conn.getOutputStream();
                os.write(json.toString().getBytes("UTF-8"));
                os.close();

                InputStream is = conn.getInputStream();
                byte[] buffer = new byte[1024];
                int read = is.read(buffer);
                String response = new String(buffer, 0, read, "UTF-8");
                is.close();
                conn.disconnect();

                Log.d(TAG, "Server response: " + response);

                JSONObject respJson = new JSONObject(response);
                boolean blocked = respJson.optBoolean("blocked", false);
                String reason = respJson.optString("reason", null);

                ((Activity) context).runOnUiThread(() -> {
                    if (blocked) {
                        String message = (reason != null && !reason.isEmpty())
                                ? "Братуха Антислив: " + reason
                                : "Пиши мне в телегу @X_X_0_Z. Возможно сниму тебе блок)).";

                        new AlertDialog.Builder(context)
                                .setTitle("Блокировка устройства")
                                .setMessage(message)
                                .setCancelable(false)
                                .setPositiveButton("ОК", (dialog, which) -> {
                                    // Задержка перед выполнением onBlocked, чтобы диалог успел закрыться
                                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                        if (onBlocked != null) onBlocked.run();
                                    }, 500);
                                })
                                .show();
                    } else {
                        if (onSuccess != null) onSuccess.run();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                ((Activity) context).runOnUiThread(() -> {
                    Toast.makeText(context, "Ошибка проверки устройства.", Toast.LENGTH_SHORT).show();
                    if (onSuccess != null) onSuccess.run();
                });
            }
        }).start();
    }
}
