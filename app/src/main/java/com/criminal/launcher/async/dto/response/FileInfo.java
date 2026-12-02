package com.criminal.launcher.async.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode
@JsonIgnoreProperties(ignoreUnknown = true)
public class FileInfo {
    private String link;
    private String path;
    private long ver;
    private long size;
    private long hash;
    public FileInfo(String link, String path, long size, long hash){
        this.link = link;
        this.path = path;
        this.size = size;
        this.hash = hash;
    }
}
