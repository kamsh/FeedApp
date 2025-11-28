package com.example.feedapp.data.prefetch;

public class PrefetchPlan {
    public final int itemsToFetch;
    public final VideoQuality quality;
    public final int priority;

    public PrefetchPlan(int itemsToFetch, VideoQuality quality, int priority) {
        this.itemsToFetch = itemsToFetch;
        this.quality = quality;
        this.priority = priority;
    }

    public enum VideoQuality {
        LOW(240), MEDIUM(480), HIGH(720), ULTRA(1080);
        
        public final int resolution;
        VideoQuality(int resolution) {
            this.resolution = resolution;
        }
    }
}