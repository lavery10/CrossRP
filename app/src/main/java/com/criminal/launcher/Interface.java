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
    @GET("https://raw.githubusercontent.com/lavery10/Cross-RP-tex/refs/heads/main/servers.json")
    Call<List<Servers>> getServers();
    @GET("https://raw.githubusercontent.com/lavery10/Cross-RP-tex/refs/heads/main/stories.json")
    Call<List<News>> getNews();
}
