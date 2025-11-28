package com.example.feedapp.ui.video;

import android.os.Handler;
import android.os.Looper;
import java.util.concurrent.atomic.AtomicBoolean;

public class BandwidthMonitoringService {
    private static final int MONITORING_INTERVAL_MS = 2000; // 2 seconds
    
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final AtomicBoolean isMonitoring = new AtomicBoolean(false);
    private final ExoPlayerPool playerPool;
    private final Runnable monitoringRunnable;
    
    public BandwidthMonitoringService(ExoPlayerPool playerPool) {
        this.playerPool = playerPool;
        this.monitoringRunnable = this::performBandwidthCheck;
    }
    
    public void startMonitoring() {
        if (isMonitoring.compareAndSet(false, true)) {
            scheduleNextCheck();
        }
    }
    
    public void stopMonitoring() {
        if (isMonitoring.compareAndSet(true, false)) {
            mainHandler.removeCallbacks(monitoringRunnable);
        }
    }
    
    private void scheduleNextCheck() {
        if (isMonitoring.get()) {
            mainHandler.postDelayed(monitoringRunnable, MONITORING_INTERVAL_MS);
        }
    }
    
    private void performBandwidthCheck() {
        if (!isMonitoring.get()) return;
        
        try {
            // Update ABR manager with current bandwidth estimate
            playerPool.getAbrManager().updateBandwidthEstimate();
            
            // Record bandwidth for CDN selection
            long currentBandwidth = playerPool.getBandwidthEstimate();
            if (currentBandwidth > 0) {
                // This would be enhanced to track per-CDN edge in production
                playerPool.getCdnSelector().recordBandwidth("current-edge", currentBandwidth);
            }
            
        } catch (Exception e) {
            // Log error but continue monitoring
        } finally {
            scheduleNextCheck();
        }
    }
}