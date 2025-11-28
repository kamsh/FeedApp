package com.example.feedapp.data.cache;

import android.content.Context;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory;
import com.google.android.exoplayer2.upstream.cache.CacheDataSource;
import java.util.concurrent.ConcurrentHashMap;

public class CacheReadWriteLayer {
    private CacheManager cacheManager;
    private DataSource.Factory cacheDataSourceFactory;
    private ConcurrentHashMap<String, Long> accessTimes = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Integer> accessCounts = new ConcurrentHashMap<>();

    public CacheReadWriteLayer(Context context, CacheManager cacheManager) {
        this.cacheManager = cacheManager;
        
        DataSource.Factory upstreamFactory = new DefaultDataSourceFactory(context, "FeedApp");
        cacheDataSourceFactory = new CacheDataSource.Factory()
            .setCache(cacheManager.getExoCache())
            .setUpstreamDataSourceFactory(upstreamFactory);
    }

    public DataSource.Factory getCacheDataSourceFactory() {
        return cacheDataSourceFactory;
    }

    public void recordAccess(String videoId) {
        accessTimes.put(videoId, System.currentTimeMillis());
        accessCounts.put(videoId, accessCounts.getOrDefault(videoId, 0) + 1);
    }

    public long getLastAccessTime(String videoId) {
        return accessTimes.getOrDefault(videoId, 0L);
    }

    public int getAccessCount(String videoId) {
        return accessCounts.getOrDefault(videoId, 0);
    }

    public boolean isCached(String videoId) {
        // Check if video is in cache
        return cacheManager.getExoCache().isCached(videoId, 0, Long.MAX_VALUE);
    }

    public void protectEntry(String videoId) {
        // Mark entry as protected from eviction (implementation depends on cache strategy)
    }
}