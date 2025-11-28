package com.example.feedapp.data.remote.api;

import com.example.feedapp.data.model.Post;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import java.util.List;

public interface PostApi {
    @GET("posts")
    Call<List<PostResponse>> getAllPosts();
    
    class PostResponse {
        public int id;
        public String title;
        public String body;
        public int userId;
    }
    
    @GET("posts/{id}")
    Call<Post> getPost(@Path("id") String id);
    
    @POST("posts/{id}/upvote")
    Call<Void> upvotePost(@Path("id") String id);
}