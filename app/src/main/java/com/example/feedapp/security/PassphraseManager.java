package com.example.feedapp.security;

import android.content.Context;
import com.example.feedapp.auth.AuthManager;
import javax.crypto.SecretKey;
import android.util.Base64;

public class PassphraseManager {
    
    public static String getUserPassphrase(Context context) {
        AuthManager authManager = AuthManager.getInstance(context);
        
        if (authManager.isLoggedIn()) {
            // Use Android Keystore for secure passphrase generation
            String userId = authManager.getUserId();
            SecretKey userKey = KeystoreManager.getOrCreateKey("user_" + userId);
            return Base64.encodeToString(userKey.getEncoded(), Base64.NO_WRAP);
        }
        
        // Fallback - use device-specific key from Keystore
        SecretKey deviceKey = KeystoreManager.getOrCreateKey("device_default");
        return Base64.encodeToString(deviceKey.getEncoded(), Base64.NO_WRAP);
    }
    
    private static String generatePassphrase(String userId, String token) {
        // Simple passphrase generation - use proper hashing in production
        return userId + "_" + token.substring(0, Math.min(token.length(), 16));
    }
}