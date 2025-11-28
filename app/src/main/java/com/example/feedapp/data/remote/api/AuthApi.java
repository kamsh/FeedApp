package com.example.feedapp.data.remote.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApi {
    @POST("auth/login")
    Call<String> login(@Body LoginRequest request);
    
    @POST("auth/signup")
    Call<String> signup(@Body SignupRequest request);
    
    class LoginRequest {
        public String email;
        public String password;
    }
    
    class SignupRequest {
        public String username;
        public String email;
        public String password;
    }
}