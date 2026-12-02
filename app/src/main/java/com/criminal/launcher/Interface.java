package com.criminal.launcher;
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/
import com.criminal.launcher.services.model.News;
import com.criminal.launcher.services.model.Servers;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface Interface {
    @GET("https://blood-russia.online/blood/servers.json")
    Call<List<Servers>> getServers();
    @GET("https://blood-russia.online/blood/stories.json")
    Call<List<News>> getNews();
}
