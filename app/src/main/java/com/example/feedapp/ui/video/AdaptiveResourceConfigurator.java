package com.example.feedapp.ui.video;

import com.example.feedapp.data.prefetch.DeviceState;
import com.example.feedapp.data.prefetch.DeviceStateProvider;

public class AdaptiveResourceConfigurator implements DeviceStateProvider.DeviceStateCallback {
    private PoolSizeCallback poolCallback;
    
    public interface PoolSizeCallback {
        void adjustPoolSize(int targetSize);
    }
    
    public void setPoolSizeCallback(PoolSizeCallback callback) {
        this.poolCallback = callback;
    }
    
    @Override
    public void onDeviceStateChanged(DeviceState state) {
        int targetSize = calculateOptimalPoolSize(state);
        if (poolCallback != null) {
            poolCallback.adjustPoolSize(targetSize);
        }
    }
    
    private int calculateOptimalPoolSize(DeviceState state) {
        // Critical conditions - minimum pool
        if (state.cpuUsage > 0.9f || state.memoryUsage > 0.9f || state.batteryLevel < 10) {
            return 1;
        }
        
        // High pressure - reduced pool
        if (state.cpuUsage > 0.7f || state.memoryUsage > 0.8f || state.batteryLevel < 20) {
            return 2;
        }
        
        // Moderate pressure - standard pool
        if (state.cpuUsage > 0.5f || state.memoryUsage > 0.6f || state.batteryLevel < 30) {
            return 3;
        }
        
        // Good conditions - full pool
        return 4;
    }
}