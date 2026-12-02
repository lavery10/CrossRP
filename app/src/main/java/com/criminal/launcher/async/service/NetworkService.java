package com.criminal.launcher.async.service;

import com.criminal.launcher.async.dto.response.LatestVersionInfoDto;
import com.criminal.launcher.async.dto.response.LoginGameResponse;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface NetworkService {



    @GET("https://files.liverussia.online/apk/test/last_apk_info.json")
    Call<LatestVersionInfoDto> getLastApkInfo();

    @POST("/game_api/register_char.php")
    @FormUrlEncoded
    Call<String> registerChar(
            @Field("serverId") int servid,
            @Field("user_login") String login,
            @Field("user_pass") String pass,
            @Field("sex") int sex,
            @Field("firstName") String firstName,
            @Field("lastName") String lastName
    );

    @POST("/game_api/transfer_char.php")
    @FormUrlEncoded
    Call<String> transferChar(
            @Field("serverId") int servid,
            @Field("user_login") String login,
            @Field("user_pass") String password,
            @Field("nick") String nick,
            @Field("pass") String pass
    );

    @POST("/game_api/register_acc.php")
    @FormUrlEncoded
    Call<String> registerAccount(
            @Field("email") String email,
            @Field("password") String password
    );

    @POST("/game_api/auth.php")
    @FormUrlEncoded
    Call<LoginGameResponse> gameLogin(@Field("email") String email, @Field("password") String password);

}
