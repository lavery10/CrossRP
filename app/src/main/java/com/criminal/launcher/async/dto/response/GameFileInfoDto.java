package com.criminal.launcher.async.dto.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class GameFileInfoDto {
    private Long allFilesSize;
    private List<FileInfo> files;
    public GameFileInfoDto(List<FileInfo> files){
        this.files = files;
    }
    public List<FileInfo> getFiles(){
        return this.files;
    }
    public void setAllFilesSize(long size) { allFilesSize = size; }
}
