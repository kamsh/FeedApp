package com.example.feedapp.data.cache;

public class CacheEntry {
    public final String videoId;
    public final long size;
    public final long lastAccessTime;
    public final int accessCount;
    public final int priority;

    public CacheEntry(String videoId, long size, long lastAccessTime, int accessCount, int priority) {
        this.videoId = videoId;
        this.size = size;
        this.lastAccessTime = lastAccessTime;
        this.accessCount = accessCount;
        this.priority = priority;
    }
}