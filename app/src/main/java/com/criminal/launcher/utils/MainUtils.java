package com.criminal.launcher.utils;


import com.criminal.launcher.async.dto.response.FileInfo;
import com.criminal.launcher.async.dto.response.LatestVersionInfoDto;
import com.criminal.launcher.domain.enums.DownloadType;
import com.criminal.launcher.services.model.News;
import com.criminal.launcher.services.model.Servers;

import java.util.ArrayList;
import java.util.List;


public class MainUtils {
    public static DownloadType TYPE = DownloadType.RELOAD_OR_ADD_PART_OF_CACHE;
    public static List<FileInfo> FILES_TO_RELOAD;
    public static List<LatestVersionInfoDto> LATEST_APK_INFO;
    public static List<News> NEWS = new ArrayList<>();
    public static List<Servers> SERVERS = new ArrayList<>();

    public static DownloadType getType() {
        return TYPE;
    }

    public static void setType(DownloadType value) {
        TYPE = value;
    }
}
