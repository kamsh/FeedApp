package com.example.feedapp.metrics;

import com.example.feedapp.utils.Logger;

public class MetricsEmitter {
    private static final String TAG = "MetricsEmitter";
    
    public static void emitError(String component, String errorType, String errorMessage) {
        Logger.e(TAG, String.format("ERROR_METRIC: component=%s, type=%s, message=%s", 
            component, errorType, errorMessage));
    }
}