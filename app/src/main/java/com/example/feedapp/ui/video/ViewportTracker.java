package com.example.feedapp.ui.video;

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ViewportTracker extends RecyclerView.OnScrollListener {
    private ViewportCallback callback;
    private LinearLayoutManager layoutManager;
    private long lastScrollTime = 0;
    private int lastScrollY = 0;
    private float currentScrollSpeed = 0f;

    public ViewportTracker(LinearLayoutManager layoutManager, ViewportCallback callback) {
        this.layoutManager = layoutManager;
        this.callback = callback;
    }

    @Override
    public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
        super.onScrolled(recyclerView, dx, dy);
        
        // Calculate scroll speed
        long currentTime = System.currentTimeMillis();
        if (lastScrollTime != 0) {
            long timeDiff = currentTime - lastScrollTime;
            if (timeDiff > 0) {
                currentScrollSpeed = Math.abs(dy) / (float) timeDiff * 1000; // pixels per second
            }
        }
        lastScrollTime = currentTime;
        lastScrollY += dy;
        
        int firstVisible = layoutManager.findFirstVisibleItemPosition();
        int lastVisible = layoutManager.findLastVisibleItemPosition();
        int firstCompletelyVisible = layoutManager.findFirstCompletelyVisibleItemPosition();
        
        if (callback != null) {
            callback.onViewportChanged(firstVisible, lastVisible, firstCompletelyVisible);
            callback.onScrollSpeedChanged(currentScrollSpeed);
        }
    }

    public interface ViewportCallback {
        void onViewportChanged(int firstVisible, int lastVisible, int firstCompletelyVisible);
        void onScrollSpeedChanged(float scrollSpeed);
    }
    
    public float getCurrentScrollSpeed() {
        return currentScrollSpeed;
    }
}