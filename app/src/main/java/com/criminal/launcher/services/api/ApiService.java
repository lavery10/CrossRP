package com.criminal.launcher.services.api;
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/
import com.criminal.launcher.Api;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiService {
    private static ApiService instance;
    private Retrofit retrofit = new Retrofit.Builder().baseUrl("https://viskinoob.ru").addConverterFactory(GsonConverterFactory.create()).build();

    public String url_cache;
    public String url_client;

    private ApiService() {
    }

    public static ApiService getInstance() {
        if (instance == null) {
            instance = new ApiService();
        }
        return instance;
    }

    public Api getApiService() {
        return this.retrofit.create(Api.class);
    }
}
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/