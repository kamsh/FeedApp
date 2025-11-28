package com.example.feedapp.ui.video;

import com.google.android.exoplayer2.DefaultLoadControl;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.upstream.DefaultAllocator;

public class CustomLoadControl extends DefaultLoadControl {
    
    private static final int MIN_BUFFER_MS = 15000;
    private static final int MAX_BUFFER_MS = 50000;
    private static final int BUFFER_FOR_PLAYBACK_MS = 2500;
    private static final int BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS = 5000;
    
    public CustomLoadControl() {
        super(
            new DefaultAllocator(true, C.DEFAULT_BUFFER_SEGMENT_SIZE),
            MIN_BUFFER_MS,
            MAX_BUFFER_MS,
            BUFFER_FOR_PLAYBACK_MS,
            BUFFER_FOR_PLAYBACK_AFTER_REBUFFER_MS,
            DefaultLoadControl.DEFAULT_TARGET_BUFFER_BYTES,
            DefaultLoadControl.DEFAULT_PRIORITIZE_TIME_OVER_SIZE_THRESHOLDS,
            DefaultLoadControl.DEFAULT_BACK_BUFFER_DURATION_MS,
            DefaultLoadControl.DEFAULT_RETAIN_BACK_BUFFER_FROM_KEYFRAME
        );
    }
}