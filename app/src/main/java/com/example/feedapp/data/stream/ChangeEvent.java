package com.example.feedapp.data.stream;

public class ChangeEvent<T> {
    public final String id;
    public final ChangeType type;
    public final T data;
    public final long timestamp;
    
    public ChangeEvent(String id, ChangeType type, T data, long timestamp) {
        this.id = id;
        this.type = type;
        this.data = data;
        this.timestamp = timestamp;
    }
    
    public enum ChangeType {
        CREATED, UPDATED, DELETED
    }
}