package com.criminal.launcher.api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiService {
    private static ApiService instance;
    private Retrofit retrofit = new Retrofit.Builder().baseUrl("https://brussia-new.reactnet.site/").addConverterFactory(GsonConverterFactory.create()).build();
    public String URL_GAME_FILES = "http://45.150.10.186/gtech/game.zip";

    // public int port;
    //public String host;
  //  public String URL_GAME_FILES;
    public String URL_CLIENT;
    public String update;
    public Integer client;
    public Integer game;

    private ApiService() {
    }

    public static ApiService getInstance() {
        if (instance == null) {
            instance = new ApiService();
        }
        return instance;
    }

    public Interface getApiService() {
        return this.retrofit.create(Interface.class);
    }
}
