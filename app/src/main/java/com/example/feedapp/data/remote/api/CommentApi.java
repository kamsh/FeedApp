package com.example.feedapp.data.remote.api;

import com.example.feedapp.data.model.Comment;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import java.util.List;

public interface CommentApi {
    @GET("comments")
    Call<List<Comment>> getAllComments();
    
    @GET("posts/{postId}/comments")
    Call<List<Comment>> getComments(@Path("postId") String postId);
    
    @POST("posts/{postId}/comments")
    Call<Comment> addComment(@Path("postId") String postId, @Body CommentRequest request);
    
    class CommentRequest {
        public String text;
        public String authorId;
    }
}