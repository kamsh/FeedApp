package com.example.feedapp.ui.video;

import com.google.android.exoplayer2.LoadControl;
import com.google.android.exoplayer2.DefaultLoadControl;
import com.google.android.exoplayer2.C;

public class ProgressiveBufferingStrategy {
    
    public static LoadControl createProgressiveLoadControl() {
        return new DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                2000,  // Min buffer: 2 seconds (start playback quickly)
                15000, // Max buffer: 15 seconds
                1000,  // Buffer for playback: 1 second (very quick start)
                2000   // Buffer for playback after rebuffer: 2 seconds
            )
            .setTargetBufferBytes(C.LENGTH_UNSET)
            .setPrioritizeTimeOverSizeThresholds(true) // Prioritize time-based buffering
            .build();
    }
    
    public static LoadControl createAdaptiveLoadControl(boolean isLowBandwidth) {
        if (isLowBandwidth) {
            return new DefaultLoadControl.Builder()
                .setBufferDurationsMs(1500, 10000, 500, 1000) // Even more aggressive for low bandwidth
                .setPrioritizeTimeOverSizeThresholds(true)
                .build();
        }
        return createProgressiveLoadControl();
    }
}