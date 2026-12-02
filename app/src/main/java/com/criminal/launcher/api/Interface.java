package com.criminal.launcher.api;

import static java.lang.String.valueOf;

import retrofit2.Call;
import retrofit2.http.GET;

public interface Interface {
    String apulink = "https://cross.volya-mobile.ru/api.json";

    @GET(apulink)
    Call<Links> getLinks();


}
