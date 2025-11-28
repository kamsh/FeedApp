package com.example.feedapp.data.cache;

import com.example.feedapp.data.prefetch.DeviceState;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

public class CacheEvictionManager {
    private CacheManager cacheManager;
    private DeviceState currentDeviceState;

    public CacheEvictionManager(CacheManager cacheManager) {
        this.cacheManager = cacheManager;
    }

    public void updateDeviceState(DeviceState deviceState) {
        this.currentDeviceState = deviceState;
    }

    public void evictForSpace(long requiredSpace) {
        long availableSpace = cacheManager.getAvailableSpace();
        if (availableSpace >= requiredSpace) {
            return; // Sufficient space already available
        }
        
        List<CacheEntry> entries = cacheManager.getEntries();
        List<CacheEntry> toEvict = selectEntriesForEviction(entries, requiredSpace - availableSpace);
        
        for (CacheEntry entry : toEvict) {
            cacheManager.remove(entry);
        }
    }

    private List<CacheEntry> selectEntriesForEviction(List<CacheEntry> entries, long requiredSpace) {
        // Sort by LRU logic (oldest access time first)
        Collections.sort(entries, new Comparator<CacheEntry>() {
            @Override
            public int compare(CacheEntry a, CacheEntry b) {
                // LRU: oldest access time evicted first
                int timeCompare = Long.compare(a.lastAccessTime, b.lastAccessTime);
                if (timeCompare != 0) {
                    return timeCompare;
                }
                // Tiebreaker: lower priority evicted first
                return Integer.compare(a.priority, b.priority);
            }
        });

        // Select entries until we have enough space
        List<CacheEntry> toEvict = new java.util.ArrayList<>();
        long freedSpace = 0;
        
        for (CacheEntry entry : entries) {
            if (freedSpace >= requiredSpace) break;
            
            // Don't evict content currently in use
            if (cacheManager.isInUse(entry.videoId)) {
                continue;
            }
            
            // Don't evict high priority content on low battery
            if (currentDeviceState != null && 
                currentDeviceState.batteryLevel < 20 && 
                entry.priority > 2) {
                continue;
            }
            
            toEvict.add(entry);
            freedSpace += entry.size;
        }
        
        return toEvict;
    }
    
    public void expireStaleContent() {
        List<CacheEntry> entries = cacheManager.getEntries();
        long currentTime = System.currentTimeMillis();
        long TTL_THRESHOLD = 7 * 24 * 60 * 60 * 1000L; // 7 days
        
        for (CacheEntry entry : entries) {
            // Remove expired TTL content
            if (currentTime - entry.lastAccessTime > TTL_THRESHOLD) {
                cacheManager.remove(entry);
            }
            
            // Remove low priority content on low storage
            if (currentDeviceState != null && 
                currentDeviceState.memoryUsage > 0.9f && 
                entry.priority < 2) {
                cacheManager.remove(entry);
            }
        }
    }
}