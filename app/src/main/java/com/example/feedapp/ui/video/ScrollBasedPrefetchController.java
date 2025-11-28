package com.example.feedapp.ui.video;

import com.example.feedapp.data.prefetch.PrefetchExecutor;
import com.example.feedapp.data.model.Video;
import java.util.List;

public class ScrollBasedPrefetchController {
    private static final float FAST_SCROLL_THRESHOLD = 1000f; // pixels/second
    private static final long DEBOUNCE_DELAY = 300; // ms
    
    private PrefetchExecutor prefetchExecutor;
    private long lastScrollTime = 0;
    private boolean isFastScrolling = false;
    
    public ScrollBasedPrefetchController(PrefetchExecutor prefetchExecutor) {
        this.prefetchExecutor = prefetchExecutor;
    }
    
    public void onScrollSpeedChanged(float scrollSpeed, List<Video> videos, int firstVisible, int lastVisible) {
        long currentTime = System.currentTimeMillis();
        
        if (scrollSpeed > FAST_SCROLL_THRESHOLD) {
            // Fast scroll detected - cancel prefetch
            if (!isFastScrolling) {
                isFastScrolling = true;
                prefetchExecutor.cancelOutOfViewportPrefetch(videos, firstVisible, lastVisible);
            }
        } else {
            // Normal scroll - resume prefetch after debounce
            if (isFastScrolling && (currentTime - lastScrollTime) > DEBOUNCE_DELAY) {
                isFastScrolling = false;
                resumePrefetch(videos, firstVisible, lastVisible);
            }
        }
        
        lastScrollTime = currentTime;
    }
    
    private void resumePrefetch(List<Video> videos, int firstVisible, int lastVisible) {
        // Resume prefetch for visible items
        int prefetchStart = Math.max(0, firstVisible - 1);
        int prefetchEnd = Math.min(videos.size() - 1, lastVisible + 2);
        
        for (int i = prefetchStart; i <= prefetchEnd; i++) {
            if (i >= 0 && i < videos.size()) {
                prefetchExecutor.prefetchVideos(videos, i);
            }
        }
    }
}