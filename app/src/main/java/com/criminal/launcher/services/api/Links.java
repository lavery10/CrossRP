package com.criminal.launcher.services.api;
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/
import com.google.gson.annotations.SerializedName;

public class Links {
    @SerializedName("URL_GAME_FILES")
    private String URL_GAME_FILES;

    @SerializedName("URL_CLIENT")
    private String URL_CLIENT;
    
    public Links() {
    }
    public final String getUrlFiles() {
        return this.URL_GAME_FILES;
    }
    public final String getUrlClient() {
        return this.URL_CLIENT;
    }
}
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/