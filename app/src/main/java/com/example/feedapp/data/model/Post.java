package com.example.feedapp.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "posts")
public class Post {
    @PrimaryKey @NonNull
    public String id;
    public String title;
    public String content;
    public String authorId;
    public String communityId;
    public boolean needsSync = false;  // Client update flag
    public String syncOperation;       // CREATE, UPDATE, DELETE, LIKE

    public Post(String id, String title, String content, String authorId, String communityId) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.authorId = authorId;
        this.communityId = communityId;
    }
}