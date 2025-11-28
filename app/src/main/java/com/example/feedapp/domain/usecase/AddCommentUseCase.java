package com.example.feedapp.domain.usecase;

import com.example.feedapp.data.model.Comment;

public class AddCommentUseCase {
    
    public boolean execute(String postId, String authorId, String text) {
        Comment comment = new Comment(generateId(), postId, authorId, text);
        // Add comment logic here
        return true;
    }
    
    private String generateId() {
        return String.valueOf(System.currentTimeMillis());
    }
}