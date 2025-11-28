package com.example.feedapp.data.prefetch;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.BatteryManager;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DeviceStateProvider {
    private Context context;
    private DeviceStateCallback callback;
    private ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    private float currentScrollSpeed = 0f;
    private float currentEngagement = 0.5f;
    private BroadcastReceiver systemReceiver;

    public DeviceStateProvider(Context context) {
        this.context = context;
        setupSystemReceiver();
    }

    public void startPolling(DeviceStateCallback callback) {
        this.callback = callback;
        registerSystemReceiver();
        executor.scheduleAtFixedRate(this::pollDeviceState, 0, 2, TimeUnit.SECONDS);
    }

    public void updateScrollSpeed(float scrollSpeed) {
        this.currentScrollSpeed = scrollSpeed;
    }

    public void updateEngagement(float engagement) {
        this.currentEngagement = engagement;
    }

    private void pollDeviceState() {
        DeviceState state = new DeviceState(
            getCpuUsage(),
            getMemoryUsage(),
            getBatteryLevel(),
            getNetworkType(),
            currentScrollSpeed,
            currentEngagement
        );
        if (callback != null) {
            callback.onDeviceStateChanged(state);
        }
    }

    private float getCpuUsage() {
        try {
            java.io.RandomAccessFile reader = new java.io.RandomAccessFile("/proc/stat", "r");
            String load = reader.readLine();
            reader.close();
            
            String[] toks = load.split(" +");
            long idle1 = Long.parseLong(toks[4]);
            long cpu1 = Long.parseLong(toks[2]) + Long.parseLong(toks[3]) + Long.parseLong(toks[5])
                      + Long.parseLong(toks[6]) + Long.parseLong(toks[7]) + Long.parseLong(toks[8]);
            
            Thread.sleep(100);
            
            reader = new java.io.RandomAccessFile("/proc/stat", "r");
            load = reader.readLine();
            reader.close();
            
            toks = load.split(" +");
            long idle2 = Long.parseLong(toks[4]);
            long cpu2 = Long.parseLong(toks[2]) + Long.parseLong(toks[3]) + Long.parseLong(toks[5])
                      + Long.parseLong(toks[6]) + Long.parseLong(toks[7]) + Long.parseLong(toks[8]);
            
            return (float)(cpu2 - cpu1) / ((cpu2 + idle2) - (cpu1 + idle1));
        } catch (Exception e) {
            return 0.3f; // Fallback
        }
    }

    private float getMemoryUsage() {
        Runtime runtime = Runtime.getRuntime();
        return (float) (runtime.totalMemory() - runtime.freeMemory()) / runtime.maxMemory();
    }

    private int getBatteryLevel() {
        BatteryManager bm = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
        return bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
    }

    private DeviceState.NetworkType getNetworkType() {
        ConnectivityManager cm = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
        if (activeNetwork == null) return DeviceState.NetworkType.OFFLINE;
        if (activeNetwork.getType() == ConnectivityManager.TYPE_WIFI) return DeviceState.NetworkType.WIFI;
        return DeviceState.NetworkType.MOBILE_4G;
    }

    private void setupSystemReceiver() {
        systemReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (Intent.ACTION_BATTERY_LOW.equals(action) || 
                    ConnectivityManager.CONNECTIVITY_ACTION.equals(action)) {
                    pollDeviceState(); // Only respond to critical changes
                }
            }
        };
    }
    
    private void registerSystemReceiver() {
        IntentFilter filter = new IntentFilter();
        filter.addAction(Intent.ACTION_BATTERY_LOW); // Only critical battery events
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION); // Network changes
        context.registerReceiver(systemReceiver, filter);
    }
    
    public void stopPolling() {
        if (systemReceiver != null) {
            context.unregisterReceiver(systemReceiver);
        }
        executor.shutdown();
    }

    public interface DeviceStateCallback {
        void onDeviceStateChanged(DeviceState state);
    }
}