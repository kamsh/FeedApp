package com.example.feedapp.data.local.dao;

import androidx.room.*;
import com.example.feedapp.data.model.Comment;
import java.util.List;

@Dao
public interface CommentDao {
    @Query("SELECT * FROM comments")
    List<Comment> getAllComments();
    
    @Insert
    void insertComment(Comment comment);
    
    @Delete
    void deleteComment(Comment comment);
    
    @Insert
    void insertAll(List<Comment> comments);
}