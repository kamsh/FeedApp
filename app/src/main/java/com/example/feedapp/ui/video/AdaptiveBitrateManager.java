package com.example.feedapp.ui.video;

import android.app.ActivityManager;
import android.content.Context;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.trackselection.AdaptiveTrackSelection;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.upstream.BandwidthMeter;
import java.util.concurrent.atomic.AtomicLong;

public class AdaptiveBitrateManager {
    private static final long BANDWIDTH_DROP_THRESHOLD = 0.7f; // 30% drop triggers immediate downgrade
    private static final long BANDWIDTH_STABLE_THRESHOLD = 1.2f; // 20% increase for cautious upgrade
    private static final int HYSTERESIS_COUNT = 3; // Prevent oscillation
    private static final long LOW_MEMORY_THRESHOLD = 512 * 1024 * 1024; // 512MB
    
    private final BandwidthMeter bandwidthMeter;
    private final DefaultTrackSelector trackSelector;
    private final boolean isLowMemoryDevice;
    
    private AtomicLong lastBandwidth = new AtomicLong(0);
    private int stableUpgradeCount = 0;
    private long lastSwitchTime = 0;
    
    private final Context context;
    
    public AdaptiveBitrateManager(Context context, BandwidthMeter bandwidthMeter) {
        this.context = context;
        this.bandwidthMeter = bandwidthMeter;
        this.isLowMemoryDevice = isLowMemoryDevice(context);
        this.trackSelector = createTrackSelector();
    }
    
    private DefaultTrackSelector createTrackSelector() {
        return new DefaultTrackSelector(context, new AdaptiveTrackSelection.Factory(
            0, // Min duration for quality increase (immediate)
            AdaptiveTrackSelection.DEFAULT_MAX_DURATION_FOR_QUALITY_DECREASE_MS,
            AdaptiveTrackSelection.DEFAULT_MIN_DURATION_TO_RETAIN_AFTER_DISCARD_MS,
            bandwidthMeter
        ));
    }
    
    public void updateBandwidthEstimate() {
        long currentBandwidth = bandwidthMeter.getBitrateEstimate();
        long previousBandwidth = lastBandwidth.get();
        
        if (previousBandwidth > 0) {
            float ratio = (float) currentBandwidth / previousBandwidth;
            
            // Immediate downgrade on bandwidth drop
            if (ratio < BANDWIDTH_DROP_THRESHOLD) {
                forceQualityDowngrade();
                stableUpgradeCount = 0;
            }
            // Cautious upgrade when stable
            else if (ratio > BANDWIDTH_STABLE_THRESHOLD) {
                stableUpgradeCount++;
                if (stableUpgradeCount >= HYSTERESIS_COUNT) {
                    allowQualityUpgrade();
                    stableUpgradeCount = 0;
                }
            } else {
                stableUpgradeCount = Math.max(0, stableUpgradeCount - 1);
            }
        }
        
        lastBandwidth.set(currentBandwidth);
    }
    
    private void forceQualityDowngrade() {
        long currentTime = System.currentTimeMillis();
        if (currentTime - lastSwitchTime > 2000) { // Prevent rapid switching
            DefaultTrackSelector.Parameters params = trackSelector.getParameters()
                .buildUpon()
                .setMaxVideoBitrate((int)(lastBandwidth.get() * 0.8f)) // 80% of current bandwidth
                .build();
            trackSelector.setParameters(params);
            lastSwitchTime = currentTime;
        }
    }
    
    private void allowQualityUpgrade() {
        DefaultTrackSelector.Parameters params = trackSelector.getParameters()
            .buildUpon()
            .setMaxVideoBitrate(Integer.MAX_VALUE) // Remove bitrate cap
            .build();
        trackSelector.setParameters(params);
    }
    
    public DefaultTrackSelector getTrackSelector() {
        return trackSelector;
    }
    
    public int getOptimalBufferDuration() {
        return isLowMemoryDevice ? 8000 : 15000; // Shorter buffer on low-memory devices
    }
    
    private boolean isLowMemoryDevice(Context context) {
        ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        return am.isLowRamDevice() || getTotalMemory(am) < LOW_MEMORY_THRESHOLD;
    }
    
    private long getTotalMemory(ActivityManager am) {
        ActivityManager.MemoryInfo memInfo = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(memInfo);
        return memInfo.totalMem;
    }
}