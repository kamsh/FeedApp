package com.example.feedapp.data.local.dao;

import androidx.room.*;
import androidx.lifecycle.LiveData;
import static androidx.room.OnConflictStrategy.*;
import com.example.feedapp.data.model.Post;
import java.util.List;

@Dao
public interface PostDao {
    @Query("SELECT * FROM posts")
    LiveData<List<Post>> getAllPosts();
    
    @Query("SELECT * FROM posts")
    List<Post> getAllPostsSync();
    
    @Insert
    void insertPost(Post post);
    
    @Insert(onConflict = REPLACE)
    void insertAll(List<Post> posts);
    
    @Delete
    void deletePost(Post post);
    
    @Query("SELECT * FROM posts WHERE needsSync = 1")
    List<Post> getPendingSyncPosts();
    
    @Query("UPDATE posts SET needsSync = 0, syncOperation = null WHERE id = :postId")
    void markAsSynced(String postId);
}