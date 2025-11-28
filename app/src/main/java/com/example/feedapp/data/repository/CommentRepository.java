package com.example.feedapp.data.repository;

import com.example.feedapp.data.local.dao.CommentDao;
import com.example.feedapp.data.model.Comment;
import com.example.feedapp.data.mock.MockDataProvider;
import java.util.List;

public class CommentRepository {
    private CommentDao commentDao;

    public CommentRepository(CommentDao commentDao) {
        this.commentDao = commentDao;
    }

    public List<Comment> getAllComments() {
        List<Comment> comments = commentDao.getAllComments();
        if (comments.isEmpty()) {
            List<Comment> mockComments = MockDataProvider.getMockComments();
            insertAll(mockComments);
            return mockComments;
        }
        return comments;
    }

    public void insertComment(Comment comment) {
        commentDao.insertComment(comment);
    }

    public void deleteComment(Comment comment) {
        commentDao.deleteComment(comment);
    }
    
    public void insertAll(List<Comment> comments) {
        commentDao.insertAll(comments);
    }
}