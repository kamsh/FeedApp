package com.example.feedapp.auth;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class AuthorizationManager {
    private static AuthorizationManager instance;
    private Set<Permission> userPermissions = new HashSet<>();
    
    private AuthorizationManager() {}
    
    public static synchronized AuthorizationManager getInstance() {
        if (instance == null) {
            instance = new AuthorizationManager();
        }
        return instance;
    }
    
    public void setUserPermissions(Permission... permissions) {
        userPermissions.clear();
        userPermissions.addAll(Arrays.asList(permissions));
    }
    
    public boolean hasPermission(Permission permission) {
        return userPermissions.contains(permission) || userPermissions.contains(Permission.ADMIN);
    }
    
    public void clearPermissions() {
        userPermissions.clear();
    }
}