package com.example.feedapp.data.cache;

import android.content.Context;
import com.google.android.exoplayer2.database.StandaloneDatabaseProvider;
import com.google.android.exoplayer2.upstream.cache.SimpleCache;
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor;
import java.io.File;
import java.util.List;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;

public class CacheManager {
    private static CacheManager instance;
    private SimpleCache cache;
    private CacheEvictionManager evictionManager;
    private Set<String> activeVideoIds = new HashSet<>();
    private static final long MAX_CACHE_SIZE = 500 * 1024 * 1024; // 500MB

    private CacheManager(Context context) {
        File cacheDir = new File(context.getCacheDir(), "media_cache"); // All media types
        cache = new SimpleCache(
            cacheDir,
            new LeastRecentlyUsedCacheEvictor(MAX_CACHE_SIZE),
            new StandaloneDatabaseProvider(context)
        );
        evictionManager = new CacheEvictionManager(this);
    }
    
    public static synchronized CacheManager getInstance(Context context) {
        if (instance == null) {
            instance = new CacheManager(context.getApplicationContext());
        }
        return instance;
    }

    public long getCacheSize() {
        return cache.getCacheSpace();
    }

    public List<CacheEntry> getEntries() {
        List<CacheEntry> entries = new ArrayList<>();
        // Mock implementation - in real app, iterate through cache keys
        return entries;
    }

    public void remove(CacheEntry entry) {
        cache.removeResource(entry.videoId);
    }

    public SimpleCache getExoCache() {
        return cache;
    }

    public void requestEviction(long requiredSpace) {
        evictionManager.evictForSpace(requiredSpace);
    }
    
    public long getAvailableSpace() {
        return MAX_CACHE_SIZE - getCacheSize();
    }
    
    public boolean isInUse(String videoId) {
        return activeVideoIds.contains(videoId);
    }
    
    public void markAsInUse(String videoId) {
        activeVideoIds.add(videoId);
    }
    
    public void markAsNotInUse(String videoId) {
        activeVideoIds.remove(videoId);
    }

    public void release() {
        if (cache != null) {
            cache.release();
        }
        activeVideoIds.clear();
        instance = null;
    }
}