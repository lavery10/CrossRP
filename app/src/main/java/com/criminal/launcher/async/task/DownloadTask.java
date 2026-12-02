//package com.criminal.launcher.async.task;
//
//
//import android.content.Context;
//import android.os.PowerManager;
//import android.view.View;
//import android.view.WindowManager;
//import android.widget.ProgressBar;
//
//import androidx.annotation.UiThread;
//import androidx.annotation.WorkerThread;
//
//import com.criminal.launcher.activity.LoaderActivity;
//import com.criminal.launcher.async.domain.AsyncTaskResult;
//import com.criminal.launcher.async.dto.response.FileInfo;
//import com.criminal.launcher.async.dto.response.GameFileInfoDto;
//import com.criminal.launcher.async.dto.response.LatestVersionInfoDto;
//import com.criminal.launcher.async.listener.OnAsyncCriticalErrorListener;
//import com.criminal.launcher.async.listener.OnAsyncSuccessListener;
//import com.criminal.launcher.domain.enums.DownloadType;
//import com.criminal.launcher.error.apiException.ApiException;
//import com.criminal.launcher.error.apiException.ErrorContainer;
//import com.criminal.launcher.other.Lists;
//import com.criminal.launcher.services.ActivityService;
//import com.criminal.launcher.services.impl.ActivityServiceImpl;
//import com.criminal.launcher.utils.BytesTo;
//import com.criminal.launcher.utils.MainUtils;
//import com.google.firebase.crashlytics.FirebaseCrashlytics;
//
//
//import com.techyourchance.threadposter.BackgroundThreadPoster;
//import com.techyourchance.threadposter.UiThreadPoster;
//
//import org.apache.commons.lang3.StringUtils;
//
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.OutputStream;
//import java.net.HttpURLConnection;
//import java.net.ProtocolException;
//import java.net.SocketException;
//import java.net.URL;
//import java.net.UnknownHostException;
//import java.util.ArrayList;
//import java.util.Collections;
//import java.util.HashSet;
//import java.util.List;
//import java.util.Optional;
//import java.util.Set;
//import java.util.concurrent.atomic.AtomicLong;
//import java.util.zip.ZipEntry;
//import java.util.zip.ZipInputStream;
//
//import javax.net.ssl.SSLException;
//
//
//
//
//public class DownloadTask implements Listener<TaskStatus> {
//
//    private final LoaderActivity loaderActivity;
//    private final ProgressBar progressBar;
//    private final ActivityService activityService;
//
//    private OnAsyncSuccessListener onAsyncSuccessListener;
//    private OnAsyncCriticalErrorListener onAsyncCriticalErrorListener;
//
//    private PowerManager.WakeLock mWakeLock;
//
//    private long fileLengthFull;
//    private AtomicLong fileLengthMin;
//    private long total;
//    private long lastSize;
//    private Set<FileInfo> files;
//
//    private final UiThreadPoster uiThreadPoster;
//    private final BackgroundThreadPoster backgroundThreadPoster;
//    public boolean isApk;
//
//    private long totalDownloadedSize;
//    private long totalFilesSize;
//    public List<FileInfo> filesList;
//    private long lastDonwloaded;
//    private long lastTimeCalculateSpeed = System.currentTimeMillis();
//    private long lastTimeUpdateProgress = System.currentTimeMillis();
//    private long curSpeed;
//
//    public DownloadTask(LoaderActivity loaderActivity,
//                        ProgressBar progressBar) {
//        this.loaderActivity = loaderActivity;
//        this.progressBar = progressBar;
//    }
//
//    {
//        activityService = new ActivityServiceImpl();
//        uiThreadPoster = new UiThreadPoster();
//        backgroundThreadPoster = new BackgroundThreadPoster();
//    }
//
//    public void download() {
//        configureProgressBar();
//        backgroundThreadPoster.post(this::downloadGameFiles);
//    }
//
//    public void reloadCache() {
//        configureProgressBar();
//        backgroundThreadPoster.post(this::reloadGameFiles);
//    }
//
//    public void updateApk() {
//        configureProgressBar();
//        backgroundThreadPoster.post(this::downloadApk);
//    }
//
//    @WorkerThread
//    private void downloadApk() {
//        List<LatestVersionInfoDto> apkInfo = MainUtils.LATEST_APK_INFO;
//        FileInfo fileInfo = buildFileInfoForApkFile();
//
//        List<FileInfo> filesInfo = new ArrayList<>();
//        filesInfo.add(fileInfo);
//
//        fileLengthFull = apkInfo.get(0).getSize();
//        fileLengthMin = new AtomicLong(0);
//        total = 0;
//        this.totalFilesSize = apkInfo.get(0).getSize();
//        this.totalDownloadedSize = 0;
//        files = new HashSet<>(filesInfo);
//
//        try {
//            downloadAndSaveFiles(filesInfo);
//        } catch (ApiException e) {
//            uiThreadPoster.post(() -> {
//                onAsyncFinished(new AsyncTaskResult<>(e));
//            });
//        } catch (Exception e) {
//            uiThreadPoster.post(() -> {
//                onAsyncFinished(new AsyncTaskResult<>(new ApiException(ErrorContainer.DOWNLOAD_FILES_ERROR)));
//            });
//        }
//    }
//
//    private FileInfo buildFileInfoForApkFile() {
//        FileInfo fileInfo = new FileInfo("", "", 0, 0);
//        fileInfo.setLink(Lists.apkInfo.get(0).getLink());
//        fileInfo.setSize(Lists.apkInfo.get(0).getSize());
//        fileInfo.setPath(Lists.apkInfo.get(0).getPath());
//
//        return fileInfo;
//    }
//
//    @WorkerThread
//    private void reloadGameFiles() {
//        List<FileInfo> filesInfo = MainUtils.FILES_TO_RELOAD;
//        fileLengthFull = calculateSize(filesInfo);
//        fileLengthMin = new AtomicLong(0);
//        total = 0;
//        this.totalFilesSize = calculateSize(filesInfo);
//        this.totalDownloadedSize = 0;
//        files = new HashSet<>(filesInfo);
//
//        try {
//            downloadAndSaveFiles(filesInfo);
//        } catch (ApiException e) {
//            uiThreadPoster.post(() -> {
//                onAsyncFinished(new AsyncTaskResult<>(e));
//            });
//        } catch (Exception e) {
//            uiThreadPoster.post(() -> {
//                onAsyncFinished(new AsyncTaskResult<>(new ApiException(ErrorContainer.DOWNLOAD_FILES_ERROR)));
//            });
//        }
//    }
//
//    @WorkerThread
//    private void downloadGameFiles() {
//        try {
//            GameFileInfoDto gameFilesInfo = getGameFilesInfo();
//
//            fileLengthFull = gameFilesInfo.getAllFilesSize();
//            fileLengthMin = new AtomicLong(0);
//            total = 0;
//
//            files = new HashSet<>(gameFilesInfo.getFiles());
//
//            this.totalFilesSize = gameFilesInfo.getAllFilesSize();
//            this.totalDownloadedSize = 0;
//
//            downloadAndSaveFiles(gameFilesInfo.getFiles());
//        } catch (ApiException e) {
//            uiThreadPoster.post(() -> {
//                onAsyncFinished(new AsyncTaskResult<>(e));
//            });
//        } catch (Exception e) {
//            uiThreadPoster.post(() -> {
//                onAsyncFinished(new AsyncTaskResult<>(new ApiException(ErrorContainer.DOWNLOAD_FILES_ERROR)));
//            });
//        }
//    }
//
//    @WorkerThread
//    private void downloadAndSaveFilesAfterFailed(List<FileInfo> gameFilesInfo) {
//        try {
//            Optional.ofNullable(gameFilesInfo)
//                    .orElse(Collections.emptyList())
//                    .forEach(this::downloadAndSaveFile);
//
//            uiThreadPoster.post(() -> {
//                onAsyncFinished(new AsyncTaskResult<>(TaskStatus.SUCCESS));
//            });
//        } catch (ApiException e) {
//            uiThreadPoster.post(() -> {
//                onAsyncFinished(new AsyncTaskResult<>(e));
//                System.out.println(e);
//            });
//        } catch (Exception e) {
//            uiThreadPoster.post(() -> {
//                onAsyncFinished(new AsyncTaskResult<>(new ApiException(ErrorContainer.DOWNLOAD_FILES_ERROR)));
//                System.out.println(new ApiException(ErrorContainer.DOWNLOAD_FILES_ERROR));
//            });
//        }
//    }
//
//    public static long calculateSize(List<FileInfo> filesInfo) {
//        return Optional.ofNullable(filesInfo)
//                .orElse(Collections.emptyList())
//                .stream()
//                .mapToLong(FileInfo::getSize)
//                .sum();
//    }
//
//    private GameFileInfoDto getGameFilesInfo() {
//        /*URI url = URI.create(FILE_INFO_URL);
//
//        RestTemplate restTemplate = new RestTemplate();
//        restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
//        ResponseEntity<GameFileInfoDto> response = restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, GameFileInfoDto.class);
//
//        return response.getBody();*/
//        return Lists.gameFileInfoDto;
//    }
//
//    private void downloadAndSaveFiles(List<FileInfo> gameFilesInfo) {
//        Optional.ofNullable(gameFilesInfo)
//                .orElse(Collections.emptyList())
//                .forEach(this::downloadAndSaveFile);
//
//        uiThreadPoster.post(() -> {
//            onAsyncFinished(new AsyncTaskResult<>(TaskStatus.SUCCESS));
//        });
//
//    }
//
//    private void downloadAndSaveFile(FileInfo fileInfo) {
//        InputStream input = null;
//        OutputStream output = null;
//        HttpURLConnection connection = null;
//        long fileLoadedSize = 0;
//        File file = null;
//
//        try {
//            URL url = new URL(fileInfo.getLink());
//            connection = (HttpURLConnection) url.openConnection();
//            connection.connect();
//            System.out.println(url);
//            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
//                System.out.println(ErrorContainer.DOWNLOAD_FILES_ERROR);
//                throw new ApiException(ErrorContainer.DOWNLOAD_FILES_ERROR);
//            }
//
//            long fileLength = connection.getContentLengthLong();
//            input = connection.getInputStream();
//
//            file = new File(loaderActivity.getExternalFilesDir(null).toString()
//                    .concat("/")
//                    .concat(fileInfo.getPath().replace("files/", ""))
//            );
//            System.out.println(file.getName());
//            if (file.exists()) {
//                file.delete();
//            }
//
//            file.getParentFile().mkdirs();
//            if(isApk) {
//                output = new FileOutputStream(loaderActivity.getExternalFilesDir(null).toString()
//                        .concat("/")
//                        .concat(fileInfo.getPath().replace("files/", ""))
//                );
//            }else {
//                output = new FileOutputStream(loaderActivity.getExternalFilesDir(null).toString()
//                        .concat("/")
//                        .concat(fileInfo.getPath().replace("files/", "")  + ".zip")
//                );
//            }
//
//            byte[] data = new byte[1024];
//            int count;
//            while ((count = input.read(data)) != -1) {
//                output.write(data, 0, count);
//                total += count;
//                /*fileLoadedSize += count;
//
//                long speed = (long) (fileLoadedSize - lastSize) / 2; // потому что слип на 2
//                if (lastSize != fileLoadedSize) lastSize = fileLoadedSize;
//                long percent = (long) (lastSize * 100 / fileLengthFull);
//                String format = String.format("%s из %s (%s/sec)", BytesTo.convert(lastSize), BytesTo.convert(fileLengthFull), BytesTo.convert(speed));
//                if (fileLength > 0) {
//                    File finalFile = file;
//                    uiThreadPoster.post(() -> {
//                        publishProgress((int) percent, finalFile.getName(), format);
//                    });
//                }*/
//
//                long j = this.totalDownloadedSize + ((long) count);
//                this.totalDownloadedSize = j;
//                int i = (int) ((((double) j) / ((double) this.totalFilesSize)) * ((double) 100));
//                long currentTimeMillis = System.currentTimeMillis();
//                if (currentTimeMillis - this.lastTimeUpdateProgress > 30) {
//                    this.lastTimeUpdateProgress = currentTimeMillis;
//
//                    String format = String.format("%s из %s (%s / сек.)", BytesTo.convert(totalDownloadedSize), BytesTo.convert(totalFilesSize), BytesTo.convert(curSpeed));
//                    File finalFile = file;
//                    uiThreadPoster.post(() -> {
//                        publishProgress((int) i, finalFile.getName(), format);
//                    });
//                }
//                if (currentTimeMillis - this.lastTimeCalculateSpeed >= 1000) {
//                    long j2 = this.totalDownloadedSize;
//                    this.curSpeed = j2 - this.lastDonwloaded;
//                    this.lastDonwloaded = j2;
//                    this.lastTimeCalculateSpeed = currentTimeMillis;
//                }
//
//                fileLengthMin.set(total);
//            }
//            files.remove(fileInfo);
//        } catch (ApiException e) {
//            apiExceptionAction(file, e);
//            System.out.println(e);
//        } catch (UnknownHostException | SocketException | SSLException | ProtocolException e) {
//            internetDisableAction(file, fileLoadedSize);
//            System.out.println(e);
//        } catch (IOException e) {
//            noSpaceLeftOnDeviceAction(file);
//            System.out.println(e);
//        } catch (Exception e) {
//            unknownErrorAction(file, e);
//            System.out.println(e);
//        } finally {
//            afterLoadingFileCompleteAction(output, input, connection, fileInfo);
//
//        }
//
//    }
//    public static void UnZipe(String zipFile, String location) throws IOException {
//        File destDir = new File(location);
//
//        byte[] buffer = new byte[1024];
//        ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile));
//
//        ZipEntry zipEntry = zis.getNextEntry();
//
//        while (zipEntry != null) {
//
//            // fix for Windows-created archives
//            File parent = destDir.getParentFile();
//            if (!parent.isDirectory() && !parent.mkdirs()) {
//                throw new IOException("Failed to create directory " + parent);
//            }
//
//            // write file content
//            FileOutputStream fos = new FileOutputStream(destDir);
//            int len;
//            while ((len = zis.read(buffer)) > 0) {
//                fos.write(buffer, 0, len);
//            }
//            fos.close();
//
//            zipEntry = zis.getNextEntry();
//        }
//        zis.closeEntry();
//        zis.close();
//    }
//    private void deleteZip(FileInfo fileInfo){
//        String zipPath = loaderActivity.getExternalFilesDir(null).toString().concat("/").concat(fileInfo.getPath().replace("files/", ""))  + ".zip";
//        File zip = new File(zipPath);
//        System.out.println(zipPath);
//        zip.delete();
//    }
//    private void afterLoadingFileCompleteAction(OutputStream output, InputStream input, HttpURLConnection connection, FileInfo fileInfo) {
//        if(!isApk) {
//            try {
//                uiThreadPoster.post(() -> {
//                    loaderActivity.getLoading().setText("Распаковка...");
//                });
//                UnZipe(loaderActivity.getExternalFilesDir(null).toString().concat("/").concat(fileInfo.getPath().replace("files/", ""))  +  ".zip", loaderActivity.getExternalFilesDir(null).toString().concat("/").concat(fileInfo.getPath().replace("files/", "")));
//                deleteZip(fileInfo);
//            } catch (IOException e) {
//
//            }
//        }
//
//        try {
//            if (output != null)
//                output.close();
//            if (input != null)
//                input.close();
//        } catch (IOException ignored) {
//        }
//
//        if (connection != null) {
//            connection.disconnect();
//        }
//        System.out.println("startunzip");
//    }
//
//    private void apiExceptionAction(File file, ApiException e) {
//        if (file != null && file.exists()) {
//            file.delete();
//        }
//        System.out.println(file.getName());
//        throw new ApiException(e);
//    }
//
//    private void unknownErrorAction(File file, Exception e) {
//        if (file != null && file.exists()) {
//            file.delete();
//        }
//        System.out.println(file.getName());
//        FirebaseCrashlytics.getInstance().recordException(e);
//        throw new ApiException(ErrorContainer.DOWNLOAD_FILES_ERROR);
//    }
//
//    private void noSpaceLeftOnDeviceAction(File file) {
//        if (file != null && file.exists()) {
//            file.delete();
//        }
//        throw new ApiException(ErrorContainer.NO_SPACE_LEFT_ON_DEVICE);
//    }
//
//    private void internetDisableAction(File file, long fileLoadedSize) {
//        boolean isDeleted = false;
//
//        if (file != null && file.exists()) {
//            isDeleted = file.delete();
//        }
//
//        if (isDeleted) {
//            total -= fileLoadedSize;
//        }
//
//        throw new ApiException(ErrorContainer.INTERNET_WAS_DISABLE);
//    }
//
//    @UiThread
//    private void publishProgress(int progress, String path, String format) {
//        if (DownloadType.RELOAD_OR_ADD_PART_OF_CACHE.equals(MainUtils.getType())) {
//            loaderActivity.getLoadingPercent().setText(progress + "%");
//            loaderActivity.getLoading().setText("Загрузка файлов игры... "  + path + " " + format);
//            //loaderActivity.getFileName().setText(path);
//            //loaderActivity.getFileName().setText(String.format("%s из %s (%s/sec)", BytesTo.convert(fileLengthMin.longValue()), BytesTo.convert(fileLengthFull), BytesTo.convert(speed)));
//        }
//
//        if (DownloadType.UPDATE_APK.equals(MainUtils.getType())) {
//            loaderActivity.getLoadingPercent().setText(progress + "%");
//            loaderActivity.getLoading().setText("Обновление... " + path + " " + format);
//            //loaderActivity.getFileName().setText(path);
//            //loaderActivity.getFileName().setText(String.format("%s из %s (%s/sec)", BytesTo.convert(fileLengthMin.longValue()), BytesTo.convert(fileLengthFull), BytesTo.convert(speed)));
//        }
//
//        progressBar.setProgress(progress);
//    }
//
//    @Override
//    @UiThread
//    public void onAsyncFinished(AsyncTaskResult<TaskStatus> result) {
//
//        if (isInternetDisableException(result.getException())) {
//            //loaderActivity.getRepeatLoadButton().setVisibility(View.VISIBLE);
//            loaderActivity.getLoading().setText("Ошибка соединения...");
//            return;
//        }
//
//        loaderActivity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
//        if (mWakeLock.isHeld())
//            mWakeLock.release();
//        loaderActivity.getLoading().setVisibility(View.INVISIBLE);
//        loaderActivity.getLoadingPercent().setVisibility(View.INVISIBLE);
//        progressBar.setVisibility(View.INVISIBLE);
//
//        if (result.getException() != null) {
//            ApiException apiException = result.getException();
//            showErrorMessage(apiException);
//            onAsyncErrorDo();
//        } else if (onAsyncSuccessListener != null) {
//            onAsyncSuccessListener.onSuccess();
//        }
//    }
//
//    private boolean isInternetDisableException(ApiException exception) {
//        return Optional.ofNullable(exception)
//                .map(ApiException::getError)
//                .filter(ErrorContainer.INTERNET_WAS_DISABLE::equals)
//                .isPresent();
//    }
//
//    private void showErrorMessage(ApiException exception) {
//        String errorMessage = Optional.ofNullable(exception)
//                .map(ApiException::getError)
//                .map(ErrorContainer::getMessage)
//                .orElse(StringUtils.EMPTY);
//
//        activityService.showErrorMessage(errorMessage, loaderActivity);
//    }
//
//    private void onAsyncErrorDo() {
//        if (onAsyncCriticalErrorListener != null) {
//            onAsyncCriticalErrorListener.onCriticalError();
//        }
//    }
//
//
//    public void setOnAsyncSuccessListener(OnAsyncSuccessListener onClickListener) {
//        this.onAsyncSuccessListener = onClickListener;
//    }
//
//    public void setOnAsyncCriticalErrorListener(OnAsyncCriticalErrorListener onAsyncCriticalErrorListener) {
//        this.onAsyncCriticalErrorListener = onAsyncCriticalErrorListener;
//    }
//
//
//    private void configureProgressBar() {
//        loaderActivity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
//
//        PowerManager pm = (PowerManager) loaderActivity.getSystemService(Context.POWER_SERVICE);
//        mWakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, getClass().getName());
//        mWakeLock.acquire();
//        progressBar.setVisibility(View.VISIBLE);
//        progressBar.setMax(100);
//        loaderActivity.getLoading().setText("Загрузка файлов игры...");
//    }
//
//    public void repeatLoad() {
//        //loaderActivity.getRepeatLoadButton().setVisibility(View.INVISIBLE);
//        backgroundThreadPoster.post(() -> downloadAndSaveFilesAfterFailed(new ArrayList<>(files)));
//    }
//}
