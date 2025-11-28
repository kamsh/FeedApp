package com.example.feedapp.data.prefetch;

public class AdaptivePrefetchStrategy {
    private PrefetchPlan currentPlan;

    public AdaptivePrefetchStrategy() {
        this.currentPlan = new PrefetchPlan(3, PrefetchPlan.VideoQuality.MEDIUM, 1);
    }

    public void     (DeviceState deviceState) {
        PrefetchPlan newPlan = calculatePrefetchPlan(deviceState);
        
        if (!planEquals(currentPlan, newPlan)) {
            currentPlan = newPlan;
        }
    }
    
    public PrefetchPlan getCurrentPlan() {
        return currentPlan;
    }

    private PrefetchPlan calculatePrefetchPlan(DeviceState state) {
        int itemsToFetch = 3; // Default
        PrefetchPlan.VideoQuality quality = PrefetchPlan.VideoQuality.MEDIUM;
        int priority = 1;

        // Primary: Adjust based on scroll speed (most important factor)
        if (state.scrollSpeed > 10.0f) {
            // Very fast scrolling - aggressive prefetch
            itemsToFetch = 20;
            priority = 3;
        } else if (state.scrollSpeed > 5.0f) {
            // Fast scrolling - increased prefetch
            itemsToFetch = 12;
            priority = 2;
        } else if (state.scrollSpeed > 2.0f) {
            // Normal scrolling
            itemsToFetch = 6;
            priority = 1;
        } else {
            // Slow/no scrolling - minimal prefetch
            itemsToFetch = 2;
            priority = 1;
        }

        // Secondary: Adjust based on network
        if (state.networkType == DeviceState.NetworkType.WIFI) {
            quality = PrefetchPlan.VideoQuality.HIGH;
        } else if (state.networkType == DeviceState.NetworkType.MOBILE_4G) {
            quality = PrefetchPlan.VideoQuality.MEDIUM;
            itemsToFetch = Math.max(1, itemsToFetch * 3 / 4); // Reduce by 25%
        } else {
            quality = PrefetchPlan.VideoQuality.LOW;
            itemsToFetch = Math.max(1, itemsToFetch / 2); // Reduce by 50%
        }

        // Constraints: Battery and memory
        if (state.batteryLevel < 20) {
            itemsToFetch = Math.max(1, itemsToFetch / 3);
            quality = PrefetchPlan.VideoQuality.LOW;
        }

        if (state.memoryUsage > 0.8f) {
            itemsToFetch = Math.max(1, itemsToFetch / 2);
        }

        return new PrefetchPlan(itemsToFetch, quality, priority);
    }

    private boolean planEquals(PrefetchPlan plan1, PrefetchPlan plan2) {
        if (plan1 == null || plan2 == null) return plan1 == plan2;
        return plan1.itemsToFetch == plan2.itemsToFetch && 
               plan1.quality == plan2.quality && 
               plan1.priority == plan2.priority;
    }
}