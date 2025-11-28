package com.example.feedapp.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "videos")
public class Video {
    @PrimaryKey @NonNull
    public String id;
    public String title;
    public String description;
    public String videoUrl; // Primary URL (DASH/HLS manifest or progressive)
    public String hlsUrl;   // HLS manifest URL
    public String dashUrl;  // DASH manifest URL
    public String thumbnailUrl;
    public String authorId;
    public int likes;
    public int views;

    public Video(String id, String title, String description, String videoUrl, 
                 String thumbnailUrl, String authorId, int likes, int views) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.videoUrl = videoUrl;
        this.thumbnailUrl = thumbnailUrl;
        this.authorId = authorId;
        this.likes = likes;
        this.views = views;
    }
    
    public String getOptimalUrl() {
        // Prefer adaptive streams
        if (dashUrl != null && !dashUrl.isEmpty()) return dashUrl;
        if (hlsUrl != null && !hlsUrl.isEmpty()) return hlsUrl;
        return videoUrl;
    }
}