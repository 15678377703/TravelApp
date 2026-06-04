package com.example.travelapp.api;

import com.example.travelapp.User;
import com.example.travelapp.Travel;
import com.example.travelapp.Music;
import com.example.travelapp.Vlog;
import com.example.travelapp.Comment;
import java.util.List;
import java.util.Map;
import retrofit2.Call;
import retrofit2.http.*;

public interface ApiService {

    // ========== 用户相关 ==========
    @POST("api/user/register")
    Call<Map<String, Object>> register(@Body User user);

    @POST("api/user/login")
    Call<Map<String, Object>> login(@Body User user);

    // ========== 旅行记录 ==========
    @GET("travel/travel")
    Call<List<Travel>> getTravels();

    @POST("travel/travel")
    Call<Travel> createTravel(@Body Travel travel);

    @PUT("travel/travel/{id}")
    Call<Travel> updateTravel(@Path("id") Long id, @Body Travel travel);

    @DELETE("travel/travel/{id}")
    Call<Void> deleteTravel(@Path("id") Long id);

    // ========== 音乐收藏 ==========
    @GET("travel/music")
    Call<List<Music>> getMusics();

    @POST("travel/music")
    Call<Music> createMusic(@Body Music music);

    @PUT("travel/music/{id}")
    Call<Music> updateMusic(@Path("id") Long id, @Body Music music);

    @DELETE("travel/music/{id}")
    Call<Void> deleteMusic(@Path("id") Long id);

    // ========== Vlog论坛 ==========
    @GET("travel/vlog")
    Call<List<Vlog>> getVlogs();

    @POST("travel/vlog")
    Call<Vlog> createVlog(@Body Vlog vlog);

    @PUT("travel/vlog/{id}")
    Call<Vlog> updateVlog(@Path("id") Long id, @Body Vlog vlog);

    @DELETE("travel/vlog/{id}")
    Call<Void> deleteVlog(@Path("id") Long id);

    @POST("travel/vlog/{id}/like")
    Call<Vlog> likeVlog(@Path("id") Long id);

    @POST("travel/vlog/{id}/collect")
    Call<Vlog> collectVlog(@Path("id") Long id);

    // ========== 评论相关 ==========
    @GET("travel/vlog/{id}/comments")
    Call<List<Comment>> getComments(@Path("id") Long vlogId);

    @POST("travel/vlog/{id}/comments")
    Call<Comment> addComment(@Path("id") Long vlogId, @Body Comment comment);

    @DELETE("travel/comment/{id}")
    Call<Void> deleteComment(@Path("id") Long commentId);
}