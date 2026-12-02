package com.criminal.launcher.async.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LatestVersionInfoDto {
    private String version;

    private String link;

    private String path;

    private long size;

    private Boolean isCheckFilesOn;
    public LatestVersionInfoDto(String version, String link, String path, long size, boolean isCheckFilesOn){
        this.version = version;
        this.link = link;
        this.path = path;
        this.size = size;
        this.isCheckFilesOn = isCheckFilesOn;
    }
}
