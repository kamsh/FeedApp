package com.example.feedapp.data.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class User {
    @PrimaryKey @NonNull
    public String id;
    public String username;
    public String email; // SQLCipher encrypts entire database

    public User(String id, String username, String email) {
        this.id = id;
        this.username = username;
        this.email = email;
    }
}