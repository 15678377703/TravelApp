package com.example.travelapp.api;

import com.example.travelapp.Travel;
import com.example.travelapp.Music;
import com.example.travelapp.Vlog;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    @GET("travel/travel")
    Call<List<Travel>> getTravels();

    @POST("travel/travel")
    Call<Travel> createTravel(@Body Travel travel);

    @DELETE("travel/travel/{id}")
    Call<Void> deleteTravel(@Path("id") Long id);

    @GET("travel/music")
    Call<List<Music>> getMusics();

    @POST("travel/music")
    Call<Music> createMusic(@Body Music music);

    @DELETE("travel/music/{id}")
    Call<Void> deleteMusic(@Path("id") Long id);

    @GET("travel/vlog")
    Call<List<Vlog>> getVlogs();

    @POST("travel/vlog")
    Call<Vlog> createVlog(@Body Vlog vlog);

    @POST("travel/vlog/{id}/like")
    Call<Void> likeVlog(@Path("id") Long id);

    // ⬇️⬇️⬇️ 添加这一行 ⬇️⬇️⬇️
    @DELETE("travel/vlog/{id}")
    Call<Void> deleteVlog(@Path("id") Long id);
}