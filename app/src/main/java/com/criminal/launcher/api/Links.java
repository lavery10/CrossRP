package com.criminal.launcher.api;

import com.google.gson.annotations.SerializedName;

public class Links {
    @SerializedName("URL_GAME_FILES")
    private String URL_GAME_FILES;

    @SerializedName("URL_CLIENT")
    private String URL_CLIENT;

    @SerializedName("game")
    private Integer game;

    @SerializedName("client")
    private Integer client;

    @SerializedName("update")
    private String update;

    public Links() { }
    public final String getUrlFiles() {
        return URL_GAME_FILES;
    }
    public final String getUrlClient() {
        return URL_CLIENT;
    }
    public final Integer getUpdateVersion() {
        return game;
    }
    public final String getUpdateFiles() {
        return update;
    }
    public final Integer getClientVersion() { return client; }

}
