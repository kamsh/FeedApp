package com.example.feedapp.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import com.example.feedapp.R;
import com.example.feedapp.auth.AuthManager;

public class LoginFragment extends Fragment {
    private AuthManager authManager;
    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_login, container, false);
        
        authManager = AuthManager.getInstance(getContext());
        
        // Check if already logged in
        if (authManager.isLoggedIn()) {
            Navigation.findNavController(view).navigate(R.id.homeFragment);
            return view;
        }
        
        setupLoginForm(view);
        return view;
    }
    
    private void setupLoginForm(View view) {
        EditText emailInput = view.findViewById(R.id.emailInput);
        EditText passwordInput = view.findViewById(R.id.passwordInput);
        Button loginButton = view.findViewById(R.id.loginButton);
        
        loginButton.setOnClickListener(v -> {
            String email = emailInput.getText().toString();
            String password = passwordInput.getText().toString();
            
            // Mock authentication - replace with real API call
            if (!email.isEmpty() && !password.isEmpty()) {
                authManager.saveAuth("mock_token_" + System.currentTimeMillis(), "user_123");
                Navigation.findNavController(view).navigate(R.id.homeFragment);
            }
        });
    }
}