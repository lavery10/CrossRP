package com.criminal.launcher.activity;

import android.content.Intent;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.criminal.moscow.R;

import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.FileHeader;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class LoaderActivity extends AppCompatActivity {

    private static final String TAG = "LoaderActivity";

    private static final String CACHE_URL = "https://github.com/lavery10/Cross-RP-tex/releases/download/cache/cache.zip";
    private static final String MUSIC_URL = "http://wh27264.web2.maze-tech.ru/download.mp3";

    private MediaPlayer mediaPlayer;
    private File pathZip;
    private File destinationDir;

    private ProgressBar loadingProgress;
    private TextView description;
    private TextView downloadSpeed;

    private long downloadStartTime = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.launcher_download_files);

        // Не даём телефону погаснуть во время загрузки
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        // Привязка вьюх
        loadingProgress = findViewById(R.id.loadingProgress);
        description = findViewById(R.id.description);
        downloadSpeed = findViewById(R.id.downloadSpeed);

        if (loadingProgress != null) {
            loadingProgress.setMax(100);
            loadingProgress.setProgress(0);
        }
        if (description != null) {
            description.setText(getString(R.string.downloading_game_files));
        }
        if (downloadSpeed != null) {
            downloadSpeed.setText("0 MB/s");
        }

        destinationDir = getExternalFilesDir(null);
        pathZip = new File(getCacheDir(), "cache.zip");

        android.util.Log.d(TAG, "destinationDir = " + (destinationDir != null ? destinationDir.getAbsolutePath() : "null"));
        android.util.Log.d(TAG, "pathZip = " + pathZip.getAbsolutePath());

        // Музыка из интернета
        initMusic();

        // Старт логики загрузки
        startIfReady();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            try {
                mediaPlayer.stop();
            } catch (Exception ignored) {}
            mediaPlayer.release();
            mediaPlayer = null;
        }
        // Разрешаем экрану гаснуть
        getWindow().clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    // ================== МУЗЫКА ==================

    private void initMusic() {
        if (!isInternetAvailable()) {
            android.util.Log.w(TAG, "No internet, music will not be played");
            return;
        }

        mediaPlayer = new MediaPlayer();
        mediaPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
        try {
            mediaPlayer.setDataSource(MUSIC_URL);
            mediaPlayer.setLooping(true);
            mediaPlayer.setOnPreparedListener(MediaPlayer::start);
            mediaPlayer.setOnErrorListener((mp, what, extra) -> {
                android.util.Log.e(TAG, "MediaPlayer error: what=" + what + " extra=" + extra);
                try {
                    mp.reset();
                    mp.release();
                } catch (Exception ignored) {}
                mediaPlayer = null;
                return true;
            });
            mediaPlayer.prepareAsync();
        } catch (IOException e) {
            android.util.Log.e(TAG, "initMusic IOException", e);
            try {
                mediaPlayer.release();
            } catch (Exception ignored) {}
            mediaPlayer = null;
        }
    }

    // ================== ЛОГИКА ЗАГРУЗКИ ==================

    private void startIfReady() {
        if (!isInternetAvailable()) {
            showToast("Нет подключения к интернету");
            finish();
            return;
        }

        if (destinationDir == null) {
            showToast("Ошибка доступа к памяти устройства");
            finish();
            return;
        }

        // Проверка, что кеш уже распакован
        File checkFile = new File(destinationDir, "texdb/gta3.img");
        android.util.Log.d(TAG, "Check file: " + checkFile.getAbsolutePath());
        if (checkFile.exists()) {
            android.util.Log.d(TAG, "Cache already extracted, launching MainActivity");
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        if (!destinationDir.exists()) {
            //noinspection ResultOfMethodCallIgnored
            destinationDir.mkdirs();
        }

        long free = destinationDir.getFreeSpace() / 1024 / 1024;
        android.util.Log.d(TAG, "Free space: " + free + " MB");
        if (free < 2000) { // меньше 2 ГБ
            showToast("Недостаточно места: " + free + " MB");
            finish();
            return;
        }

        startDownload();
    }

    private boolean isInternetAvailable() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo netInfo = cm != null ? cm.getActiveNetworkInfo() : null;
        return netInfo != null && netInfo.isConnected();
    }

    private void startDownload() {
        OkHttpClient client = new OkHttpClient.Builder()
                .retryOnConnectionFailure(true)
                .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
                .build();

        Request request = new Request.Builder()
                .url(CACHE_URL)
                .build();

        android.util.Log.d(TAG, "Downloading cache from: " + request.url());

        downloadStartTime = System.currentTimeMillis();

        client.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(Call call, IOException e) {
                android.util.Log.e(TAG, "Download failed", e);
                runOnUiThread(() -> {
                    showToast("Ошибка загрузки: " + e.getMessage());
                    if (description != null) {
                        description.setText("Ошибка загрузки");
                    }
                });
            }

            @Override
            public void onResponse(Call call, Response response) throws IOException {
                if (!response.isSuccessful()) {
                    android.util.Log.e(TAG, "Response not successful: code=" + response.code());
                    runOnUiThread(() -> {
                        showToast("Ошибка ответа: " + response.code());
                        if (description != null) {
                            description.setText("Ошибка ответа сервера");
                        }
                    });
                    return;
                }

                if (response.body() == null) {
                    android.util.Log.e(TAG, "Response body is null");
                    runOnUiThread(() -> showToast("Пустой ответ сервера"));
                    return;
                }

                long totalSize = response.body().contentLength();
                android.util.Log.d(TAG, "Total size (contentLength) = " + totalSize);

                BufferedInputStream input = new BufferedInputStream(response.body().byteStream(), 16384);
                FileOutputStream output = new FileOutputStream(pathZip);

                byte[] buffer = new byte[16384];
                int bytesRead;
                long downloaded = 0;

                try {
                    while ((bytesRead = input.read(buffer)) != -1) {
                        output.write(buffer, 0, bytesRead);
                        downloaded += bytesRead;

                        long finalDownloaded = downloaded;
                        long finalTotalSize = totalSize;

                        runOnUiThread(() -> updateDownloadProgress(finalDownloaded, finalTotalSize));
                    }
                } catch (IOException e) {
                    android.util.Log.e(TAG, "Error while reading/writing cache.zip", e);
                    runOnUiThread(() -> showToast("Ошибка при загрузке файла"));
                    try {
                        output.close();
                    } catch (Exception ignored) {}
                    try {
                        input.close();
                    } catch (Exception ignored) {}
                    return;
                }

                try {
                    output.flush();
                    output.close();
                    input.close();
                } catch (IOException e) {
                    android.util.Log.e(TAG, "Error closing streams", e);
                }

                long fileSizeMb = pathZip.length() / 1024 / 1024;
                android.util.Log.d(TAG, "Downloaded file size = " + fileSizeMb + " MB");

                runOnUiThread(() -> showToast("Кеш скачан: " + fileSizeMb + " MB"));

                // Проверяем, что файл действительно существует и не пустой
                if (!pathZip.exists() || pathZip.length() == 0) {
                    android.util.Log.e(TAG, "cache.zip not found or empty after download");
                    runOnUiThread(() -> showToast("Ошибка: файл кеша не найден или пустой"));
                    return;
                }

                // Запуск распаковки
                android.util.Log.d(TAG, "Starting unzipArchive()");
                unzipArchive();
            }
        });
    }

    /**
     * Обновление прогресса именно скачивания (в байтах).
     */
    private void updateDownloadProgress(long downloaded, long totalSize) {
        if (loadingProgress == null) return;

        int percent = totalSize > 0 ? (int) ((downloaded / (float) totalSize) * 100f) : 0;
        loadingProgress.setProgress(percent);

        if (description != null) {
            String base = getString(R.string.downloading_game_files);
            description.setText(base + " " + percent + "%");
        }

        if (downloadSpeed != null) {
            long now = System.currentTimeMillis();
            double elapsedSec = (now - downloadStartTime) / 1000.0;
            double downloadedMb = downloaded / 1024.0 / 1024.0;
            double totalMb = totalSize > 0 ? totalSize / 1024.0 / 1024.0 : 0.0;

            double speed = elapsedSec > 0 ? downloadedMb / elapsedSec : 0.0;

            String speedStr = String.format("%.2f MB/s", speed);
            if (totalSize > 0) {
                String text = speedStr + "  (" +
                        String.format("%.2f", downloadedMb) + " / " +
                        String.format("%.2f", totalMb) + " MB)";
                downloadSpeed.setText(text);
            } else {
                downloadSpeed.setText(speedStr);
            }
        }
    }

    private void unzipArchive() {
        new Thread(() -> {
            android.util.Log.d(TAG, "unzipArchive() thread started");

            runOnUiThread(() -> {
                if (description != null) {
                    description.setText("Распаковка файлов...");
                }
                if (downloadSpeed != null) {
                    downloadSpeed.setText("");
                }
                if (loadingProgress != null) {
                    loadingProgress.setProgress(0);
                }
                showToast("Начинаю распаковку кеша...");
            });

            try {
                if (pathZip == null || !pathZip.exists() || pathZip.length() == 0) {
                    android.util.Log.e(TAG, "unzipArchive: cache.zip not found or empty");
                    runOnUiThread(() -> showToast("Файл кеша не найден или пустой"));
                    return;
                }

                if (destinationDir == null) {
                    android.util.Log.e(TAG, "unzipArchive: destinationDir is null");
                    runOnUiThread(() -> showToast("Ошибка доступа к памяти при распаковке"));
                    return;
                }

                android.util.Log.d(TAG, "Zip path: " + pathZip.getAbsolutePath());
                android.util.Log.d(TAG, "Destination: " + destinationDir.getAbsolutePath());

                ZipFile zipFile = new ZipFile(pathZip);

                if (!zipFile.isValidZipFile()) {
                    android.util.Log.e(TAG, "ZipFile is not valid");
                    runOnUiThread(() -> showToast("Архив повреждён"));
                    return;
                }

                List<FileHeader> fileHeaders = zipFile.getFileHeaders();
                int totalFiles = fileHeaders.size();
                int currentFile = 0;

                android.util.Log.d(TAG, "Files in archive: " + totalFiles);

                for (FileHeader header : fileHeaders) {
                    try {
                        zipFile.extractFile(header, destinationDir.getAbsolutePath());
                        int finalCurrentFile = ++currentFile;

                        android.util.Log.d(TAG, "Extracted: " + header.getFileName() + " (" + finalCurrentFile + "/" + totalFiles + ")");

                        runOnUiThread(() -> updateUnzipProgress(finalCurrentFile, totalFiles));
                    } catch (Exception e) {
                        android.util.Log.e(TAG, "Error extracting file: " + header.getFileName(), e);
                        runOnUiThread(() -> showToast("Ошибка распаковки файла\n" + e.getMessage()));
                        return;
                    }
                }

                // удаляем архив
                boolean deleted = pathZip.delete();
                android.util.Log.d(TAG, "cache.zip deleted: " + deleted);

                File checkFile = new File(destinationDir, "texdb/gta3.img");
                android.util.Log.d(TAG, "Check after unzip: " + checkFile.getAbsolutePath() + " exists=" + checkFile.exists());

                if (checkFile.exists()) {
                    runOnUiThread(() -> {
                        showToast("Распаковка завершена");
                        startActivity(new Intent(this, MainActivity.class));
                        overridePendingTransition(0, 0);
                        finish();
                    });
                } else {
                    runOnUiThread(() -> showToast("Файл gta3.img не найден после распаковки"));
                }

            } catch (ZipException e) {
                android.util.Log.e(TAG, "ZipException in unzipArchive", e);
                runOnUiThread(() -> showToast("Ошибка распаковки архива: " + e.getMessage()));
            } catch (Exception e) {
                android.util.Log.e(TAG, "Unexpected error in unzipArchive", e);
                runOnUiThread(() -> showToast("Критическая ошибка распаковки: " + e.getMessage()));
            }
        }).start();
    }

    /**
     * Прогресс именно распаковки (по количеству файлов, без имён).
     */
    private void updateUnzipProgress(int currentFile, int totalFiles) {
        if (loadingProgress != null && totalFiles > 0) {
            int percent = (int) ((currentFile / (float) totalFiles) * 100f);
            loadingProgress.setProgress(percent);
        }

        if (description != null) {
            description.setText("Распаковка файлов... " + currentFile + "/" + totalFiles);
        }

        if (downloadSpeed != null) {
            downloadSpeed.setText("");
        }
    }

    private void showToast(String message) {
        Toast t = Toast.makeText(this, message, Toast.LENGTH_LONG);
        t.setGravity(Gravity.BOTTOM, 0, 180);
        t.show();
    }
}
