package com.example.feedapp.utils;

import android.util.Log;

public class Logger {
    private static final String APP_TAG = "FeedApp";
    
    public static void d(String tag, String message) {
        Log.d(APP_TAG + "_" + tag, message);
    }
    
    public static void e(String tag, String message, Throwable throwable) {
        Log.e(APP_TAG + "_" + tag, message, throwable);
    }
    
    public static void e(String tag, String message) {
        Log.e(APP_TAG + "_" + tag, message);
    }
    
    public static void i(String tag, String message) {
        Log.i(APP_TAG + "_" + tag, message);
    }
    
    public static void w(String tag, String message) {
        Log.w(APP_TAG + "_" + tag, message);
    }
}