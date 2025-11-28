package com.example.feedapp.ui.video;

import com.example.feedapp.data.prefetch.DeviceStateProvider;

public class EngagementTracker {
    private DeviceStateProvider deviceStateProvider;
    private float engagementScore = 0.5f;
    
    public EngagementTracker(DeviceStateProvider deviceStateProvider) {
        this.deviceStateProvider = deviceStateProvider;
    }
    
    public void onVideoLiked(String videoId) {
        engagementScore += 0.3f;
        updateEngagementScore();
    }
    
    public void onVideoWatched(String videoId, long watchTimeMs) {
        float watchRatio = Math.min(watchTimeMs / 30000f, 1.0f);
        engagementScore += watchRatio * 0.2f;
        updateEngagementScore();
    }
    
    public void onScrollSpeedChanged(float scrollSpeed) {
        updateEngagementScore();
    }
    
    private void updateEngagementScore() {
        engagementScore = Math.max(0f, Math.min(1f, engagementScore * 0.95f));
        if (deviceStateProvider != null) {
            deviceStateProvider.updateEngagement(engagementScore);
        }
    }
}