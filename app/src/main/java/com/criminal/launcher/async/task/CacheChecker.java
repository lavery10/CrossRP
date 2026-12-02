package com.criminal.launcher.async.task;


import android.view.WindowManager;

import androidx.annotation.UiThread;
import androidx.annotation.WorkerThread;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.criminal.launcher.async.domain.AsyncTaskResult;
import com.criminal.launcher.async.dto.response.FileInfo;
import com.criminal.launcher.async.dto.response.GameFileInfoDto;
import com.criminal.launcher.async.listener.OnAsyncCriticalErrorListener;
import com.criminal.launcher.async.listener.OnAsyncSuccessListenerWithResponse;
import com.criminal.launcher.error.apiException.ApiException;
import com.criminal.launcher.error.apiException.ErrorContainer;
import com.criminal.launcher.other.Lists;
import com.criminal.launcher.services.ActivityService;
import com.criminal.launcher.services.impl.ActivityServiceImpl;
import com.criminal.launcher.ui.dialogs.DialogProgress;
import com.techyourchance.threadposter.BackgroundThreadPoster;
import com.techyourchance.threadposter.UiThreadPoster;

import org.apache.commons.lang3.StringUtils;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.zip.Adler32;



public class CacheChecker implements Listener<FileInfo[]> {

    private final FragmentActivity activity;

    private final ActivityService activityService;
    private final UiThreadPoster uiThreadPoster;
    private final BackgroundThreadPoster backgroundThreadPoster;

    private DialogProgress dialogProgress;
    private OnAsyncSuccessListenerWithResponse<FileInfo[]> onAsyncSuccessListener;
    private OnAsyncCriticalErrorListener onAsyncCriticalErrorListener;

    private final static Set<String> NOT_CHECK_BY_HASH_FILES;

    public CacheChecker(FragmentActivity activity) {
        this.activity = activity;
    }

    {
        activityService = new ActivityServiceImpl();
        uiThreadPoster = new UiThreadPoster();
        backgroundThreadPoster = new BackgroundThreadPoster();
    }

    static {
        NOT_CHECK_BY_HASH_FILES = new HashSet<>();

        NOT_CHECK_BY_HASH_FILES.add("gta_sa.set");
        NOT_CHECK_BY_HASH_FILES.add("GTASAMP10.b");
        NOT_CHECK_BY_HASH_FILES.add("SAMP/settings.ini");
        NOT_CHECK_BY_HASH_FILES.add("gtasatelem.set");
        NOT_CHECK_BY_HASH_FILES.add("SAMP/samp_log.txt");
        NOT_CHECK_BY_HASH_FILES.add("SAMP/crash_log.log");
        NOT_CHECK_BY_HASH_FILES.add("Adjustable.cfg");
        NOT_CHECK_BY_HASH_FILES.add("audio/CONFIG/AudioEventHistory.txt");
        NOT_CHECK_BY_HASH_FILES.add("data/paths/tracks3.dat");
        NOT_CHECK_BY_HASH_FILES.add("loader/blackrussia_crash.log");
        NOT_CHECK_BY_HASH_FILES.add("loader/blackrussia_client.log");
    }

    public void checkIsAllCacheFilesExist() {
        uiThreadPoster.post(() -> startProgressBar());
        backgroundThreadPoster.post(() -> checkIsFilesExist());
    }

    public void validateCache() {
        uiThreadPoster.post(() -> startProgressBar());
        backgroundThreadPoster.post(() -> checkFilesHash());
    }

    @UiThread
    private void startProgressBar() {
        activity.getWindow().setFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);

        activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        dialogProgress = new DialogProgress();
        dialogProgress.show(activity.getSupportFragmentManager(), "progressDialog");
    }

    @WorkerThread
    private void checkFilesHash() {
        try {
            GameFileInfoDto gameFilesInfo = getGameFilesInfo();
            checkHash(gameFilesInfo);
        } catch (ApiException e) {
            uiThreadPoster.post(() -> {
                onAsyncFinished(new AsyncTaskResult<>(e));
            });
        } catch (Exception e) {
            uiThreadPoster.post(() -> {
                onAsyncFinished(new AsyncTaskResult<>(new ApiException(ErrorContainer.DOWNLOAD_FILES_ERROR)));
            });
        }
    }

    @WorkerThread
    private void checkIsFilesExist() {
        try {
            GameFileInfoDto gameFilesInfo = getGameFilesInfo();
            checkIsExist(gameFilesInfo);
        } catch (ApiException e) {
            uiThreadPoster.post(() -> {
                onAsyncFinished(new AsyncTaskResult<>(e));
            });
        } catch (Exception e) {
            uiThreadPoster.post(() -> {
                onAsyncFinished(new AsyncTaskResult<>(new ApiException(ErrorContainer.DOWNLOAD_FILES_ERROR)));
            });
        }
    }

    private void checkHash(GameFileInfoDto gameFileInfo) {
        FileInfo[] filesToReload = Optional.ofNullable(gameFileInfo.getFiles())
                .orElse(Collections.emptyList())
                .stream()
                .filter(fileInfo -> !NOT_CHECK_BY_HASH_FILES.contains(fileInfo.getPath()) || isNotExistFile(fileInfo))
                .filter(this::isInvalidFile)
                .peek(this::removeFile)
                .toArray(FileInfo[]::new);

        uiThreadPoster.post(() -> {
            onAsyncFinished(new AsyncTaskResult<>(filesToReload));
        });
    }

    private void checkIsExist(GameFileInfoDto gameFileInfo) {
        FileInfo[] filesToReload = Optional.ofNullable(gameFileInfo.getFiles())
                .orElse(Collections.emptyList())
                .stream()
                .filter(this::isNotExistFile)
                .peek(this::removeFile)
                .toArray(FileInfo[]::new);

        uiThreadPoster.post(() -> {
            onAsyncFinished(new AsyncTaskResult<>(filesToReload));
        });
    }

    private void removeFile(FileInfo fileInfo) {
        String filePath = fileInfo.getPath().replace("files/", "");
        File file = new File(activity.getExternalFilesDir(null).toString()
                .concat("/")
                .concat(filePath)
        );

        if (file.exists()) {
            file.delete();
        }
    }

    private boolean isNotExistFile(FileInfo fileInfo) {
        String filePath = fileInfo.getPath().replace("files/", "");
        File file = new File(activity.getExternalFilesDir(null).toString()
                .concat("/")
                .concat(filePath)
        );

        return !file.exists();
    }

    private boolean isInvalidFile(FileInfo fileInfo) {
        String filePath = fileInfo.getPath().replace("files/", "");
        File file = new File(activity.getExternalFilesDir(null).toString()
                .concat("/")
                .concat(filePath)
        );


        /*System.out.println("{\n " +
                "\"link\": " +"\""+ fileInfo.getLink()+"\"," +
                "\n"+"\"hash\": " + fileInfo.getHash()+"," +
                "\n\"path\": \"" + fileInfo.getPath()+"\"," +
                "\n\"size\": " + file.length()+"\n},");*/





        //    !MD5.checkMD5(fileInfo.getHash(), file)
        //return !file.exists() || file.length() != fileInfo.getSize();
        return !file.exists() || checksum(file) != fileInfo.getHash();//!isValidHash(filePath, fileInfo, file);
    }


    private boolean isValidHash(String filePath, FileInfo fileInfo, File file) {
        String hash = calculateHash(activity.getExternalFilesDir(null).toString()
                .concat("/")
                .concat(filePath)
        );
       /* if(!hash.equalsIgnoreCase(fileInfo.getHash())){
            System.out.println("json hash: " + fileInfo.getHash() + " file hash: " + hash + "\n filename: " + file.getName());
        }*/

        return false;
    }

    private String calculateHash(String filename) {

//        try {
//            MessageDigest md = MessageDigest.getInstance("MD5");
//
//            try (DigestInputStream dis = new DigestInputStream(new FileInputStream(filename), md)) {
//                while (dis.read() != -1) ; // пустой цикл для очистки данных
//                md = dis.getMessageDigest();
//            }
//
//            StringBuilder result = new StringBuilder();
//
//            for (byte b : md.digest()) {
//                result.append(String.format("%02x", b));
//            }
//
//            return result.toString();
//        } catch (NoSuchAlgorithmException | IOException e) {
//            throw new RuntimeException(e);
//        }


        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] buffer = new byte[8192];

            try (InputStream is = new BufferedInputStream(new FileInputStream(filename))) {
                int read;
                while ((read = is.read(buffer)) > 0) {
                    md.update(buffer, 0, read);
                }
            }
            byte[] digest = md.digest();
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static long checksum(File file) { // TODO:оценить скорость
        try {
            // Создаем поток для чтения файла
            FileInputStream fis = new FileInputStream(file);
            BufferedInputStream bis = new BufferedInputStream(fis);

            // Вычисляем контрольную сумму для данных из потока
            Adler32 adler = new Adler32();
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = bis.read(buffer)) != -1) {
                adler.update(buffer, 0, bytesRead);
            }

            bis.close();
            fis.close();

            return adler.getValue();

        } catch (IOException e) {
            e.printStackTrace();
            return -1;
        }
    }

    private GameFileInfoDto getGameFilesInfo() {
        /*URI url = URI.create(FILE_INFO_URL);

        RestTemplate restTemplate = new RestTemplate();
        restTemplate.getMessageConverters().add(new MappingJackson2HttpMessageConverter());
        ResponseEntity<GameFileInfoDto> response = restTemplate.exchange(url, HttpMethod.GET, HttpEntity.EMPTY, GameFileInfoDto.class);

        return response.getBody();*/
        return Lists.gameFileInfoDto;
    }

    private String bytesToHex(byte[] raw) {
        if (raw == null) {
            return null;
        } else {
            StringBuilder hex = new StringBuilder(2 * raw.length);
            byte[] var2 = raw;
            int var3 = raw.length;

            for(int var4 = 0; var4 < var3; ++var4) {
                byte b = var2[var4];
                hex.append(Character.forDigit((b & 240) >> 4, 16)).append(Character.forDigit(b & 15, 16));
            }

            return hex.toString();
        }
    }

    public void setOnAsyncSuccessListener(OnAsyncSuccessListenerWithResponse<FileInfo[]> onClickListener) {
        this.onAsyncSuccessListener = onClickListener;
    }

    public void setOnAsyncCriticalErrorListener(OnAsyncCriticalErrorListener onAsyncCriticalErrorListener) {
        this.onAsyncCriticalErrorListener = onAsyncCriticalErrorListener;
    }

    @UiThread
    @Override
    public void onAsyncFinished(AsyncTaskResult<FileInfo[]> result) {
        activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        activity.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        //dialogProgress.dismiss();
        // test ы
        Fragment prev = activity.getSupportFragmentManager().findFragmentByTag("progressDialog");
        if (prev != null) {
            DialogFragment df = (DialogFragment) prev;
            df.dismiss();
        }

        if (result.getException() != null) {
            ApiException apiException = result.getException();
            showErrorMessage(apiException);
            onAsyncErrorDo();
        } else if (onAsyncSuccessListener != null) {
            onAsyncSuccessListener.onSuccess(result.getResult());
        }
    }

    private void showErrorMessage(ApiException exception) {
        String errorMessage = Optional.ofNullable(exception)
                .map(ApiException::getError)
                .map(ErrorContainer::getMessage)
                .orElse(StringUtils.EMPTY);

        activityService.showErrorMessage(errorMessage, activity);
    }

    private void onAsyncErrorDo() {
        if (onAsyncCriticalErrorListener != null) {
            onAsyncCriticalErrorListener.onCriticalError();
        }
    }
}
