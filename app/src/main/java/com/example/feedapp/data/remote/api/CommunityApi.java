package com.example.feedapp.data.remote.api;

import com.example.feedapp.data.model.Community;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import java.util.List;

public interface CommunityApi {
    @GET("communities")
    Call<List<Community>> getAllCommunities();
    
    @GET("communities/{id}")
    Call<Community> getCommunity(@Path("id") String id);
}