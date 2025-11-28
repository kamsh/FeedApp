package com.example.feedapp.data.repository;

import android.content.Context;
import com.example.feedapp.data.local.db.AppDatabase;

public class RepoFactory {
    private static PostRepository postRepository;
    private static CommentRepository commentRepository;
    private static CommunityRepository communityRepository;
    
    public static synchronized PostRepository getPostRepository(Context context) {
        if (postRepository == null) {
            AppDatabase db = AppDatabase.getDatabase(context);
            postRepository = new PostRepository(db.postDao());
        }
        return postRepository;
    }
    
    public static synchronized CommentRepository getCommentRepository(Context context) {
        if (commentRepository == null) {
            AppDatabase db = AppDatabase.getDatabase(context);
            commentRepository = new CommentRepository(db.commentDao());
        }
        return commentRepository;
    }
    
    public static synchronized CommunityRepository getCommunityRepository(Context context) {
        if (communityRepository == null) {
            AppDatabase db = AppDatabase.getDatabase(context);
            communityRepository = new CommunityRepository(db.communityDao());
        }
        return communityRepository;
    }
    
    private static VideoRepository videoRepository;
    
    public static synchronized VideoRepository getVideoRepository(Context context) {
        if (videoRepository == null) {
            AppDatabase db = AppDatabase.getDatabase(context);
            videoRepository = new VideoRepository(db.videoDao());
        }
        return videoRepository;
    }
    
    public static CacheManager getCacheManager(Context context) {
        return CacheManager.getInstance(context); // Singleton for all media types
    }
}