package com.example.feedapp.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "communities")
public class Community {
    @PrimaryKey @NonNull
    public String id;
    public String name;
    public String description;

    public Community(String id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
    }
    
    @Override
    public String toString() {
        return name;
    }
}