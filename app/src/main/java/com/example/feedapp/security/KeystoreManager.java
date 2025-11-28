package com.example.feedapp.security;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.security.KeyStore;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

public class KeystoreManager {
    private static final String KEYSTORE_PROVIDER = "AndroidKeyStore";
    private static final String KEY_ALIAS_PREFIX = "FeedApp_";
    
    public static SecretKey getOrCreateKey(String keyAlias) {
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);
            
            String fullAlias = KEY_ALIAS_PREFIX + keyAlias;
            
            if (!keyStore.containsAlias(fullAlias)) {
                generateKey(fullAlias);
            }
            
            return (SecretKey) keyStore.getKey(fullAlias, null);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get or create key", e);
        }
    }
    
    private static void generateKey(String keyAlias) throws Exception {
        KeyGenerator keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER);
            
        KeyGenParameterSpec keyGenParameterSpec = new KeyGenParameterSpec.Builder(
            keyAlias, KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(false)
            .build();
            
        keyGenerator.init(keyGenParameterSpec);
        keyGenerator.generateKey();
    }
    
    public static void deleteKey(String keyAlias) {
        try {
            KeyStore keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER);
            keyStore.load(null);
            keyStore.deleteEntry(KEY_ALIAS_PREFIX + keyAlias);
        } catch (Exception e) {
            // Key doesn't exist or already deleted
        }
    }
}