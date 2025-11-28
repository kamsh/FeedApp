package com.example.feedapp.data.prefetch;

public class DeviceState {
    public final float cpuUsage;
    public final float memoryUsage;
    public final int batteryLevel;
    public final NetworkType networkType;
    public final float scrollSpeed;
    public final float engagementScore;

    public DeviceState(float cpuUsage, float memoryUsage, int batteryLevel, 
                      NetworkType networkType, float scrollSpeed, float engagementScore) {
        this.cpuUsage = cpuUsage;
        this.memoryUsage = memoryUsage;
        this.batteryLevel = batteryLevel;
        this.networkType = networkType;
        this.scrollSpeed = scrollSpeed;
        this.engagementScore = engagementScore;
    }

    public enum NetworkType {
        WIFI, MOBILE_4G, MOBILE_3G, OFFLINE
    }
}