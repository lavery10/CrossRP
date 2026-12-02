package com.criminal.launcher;
/**********************
 *******************
 WEIKTON x ERROR
 *******************
 **********************/
import static java.lang.String.valueOf;


/*

         - Project made by Weikton (vk.com/ne.weikton)

*/

import com.criminal.launcher.services.api.Links;

import retrofit2.Call;
import retrofit2.http.GET;

public interface Api {
    @GET("https://insilio-rp.online/api.json")
    Call<Links> getLinks();
}
