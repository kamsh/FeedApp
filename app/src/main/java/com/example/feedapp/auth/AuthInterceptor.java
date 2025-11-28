package com.example.feedapp.auth;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import java.io.IOException;

public class AuthInterceptor implements Interceptor {
    private AuthManager authManager;
    
    public AuthInterceptor(AuthManager authManager) {
        this.authManager = authManager;
    }
    
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        
        if (authManager.isLoggedIn()) {
            Request authenticated = original.newBuilder()
                .header("Authorization", "Bearer " + authManager.getToken())
                .build();
            return chain.proceed(authenticated);
        }
        
        return chain.proceed(original);
    }
}