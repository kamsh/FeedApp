package com.example.feedapp.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "comments")
public class Comment {
    @PrimaryKey @NonNull
    public String id;
    public String postId;
    public String authorId;
    public String text;

    public Comment(String id, String postId, String authorId, String text) {
        this.id = id;
        this.postId = postId;
        this.authorId = authorId;
        this.text = text;
    }
}