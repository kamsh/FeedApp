package com.example.feedapp.data.sync;

public class SyncOperation {
    public final String id;
    public final SyncPriority priority;
    public final String entityType;
    public final String entityId;
    public final String operation;
    public final String data;
    public final long timestamp;
    public final int retryCount;
    
    public SyncOperation(String id, SyncPriority priority, String entityType, 
                        String entityId, String operation, String data) {
        this.id = id;
        this.priority = priority;
        this.entityType = entityType;
        this.entityId = entityId;
        this.operation = operation;
        this.data = data;
        this.timestamp = System.currentTimeMillis();
        this.retryCount = 0;
    }
    
    public enum SyncPriority {
        URGENT,     // Immediate sync - UI waits
        BACKGROUND  // Deferred sync - WorkManager handles
    }
}