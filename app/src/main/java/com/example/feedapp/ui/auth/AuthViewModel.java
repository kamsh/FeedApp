package com.example.feedapp.ui.auth;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

public class AuthViewModel extends ViewModel {
    private MutableLiveData<Boolean> isLoggedIn = new MutableLiveData<>();

    public LiveData<Boolean> getIsLoggedIn() {
        return isLoggedIn;
    }

    public void login(String username, String password) {
        isLoggedIn.setValue(true);
    }

    public void signup(String username, String email, String password) {
        isLoggedIn.setValue(true);
    }
}