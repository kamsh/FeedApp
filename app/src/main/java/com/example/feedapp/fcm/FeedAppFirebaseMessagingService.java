package com.example.feedapp.fcm;

import android.util.Log;
import com.google.firebase.messaging.FirebaseMessagingService;
import com.google.firebase.messaging.RemoteMessage;
import com.example.feedapp.data.repository.PostRepository;
import com.example.feedapp.data.repository.RepoFactory;
import com.example.feedapp.data.model.Post;
import java.util.Map;

public class FeedAppFirebaseMessagingService extends FirebaseMessagingService {
    private static final String TAG = "FCMService";

    @Override
    public void onMessageReceived(RemoteMessage remoteMessage) {
        super.onMessageReceived(remoteMessage);
        
        Map<String, String> data = remoteMessage.getData();
        String action = data.get("action");
        
        if ("update_post".equals(action)) {
            updatePostFromFCM(data);
        } else if ("new_post".equals(action)) {
            addNewPostFromFCM(data);
        } else if ("delete_post".equals(action)) {
            deletePostFromFCM(data);
        }
    }

    private void updatePostFromFCM(Map<String, String> data) {
        try {
            PostRepository postRepository = RepoFactory.getPostRepository(this);
            
            Post post = new Post(
                data.get("id"),
                data.get("title"),
                data.get("content"),
                data.get("communityId"),
                data.get("authorId"),
                Long.parseLong(data.get("timestamp"))
            );
            
            postRepository.updatePost(post);
        } catch (Exception e) {
            Log.e(TAG, "Error updating post from FCM", e);
        }
    }

    private void addNewPostFromFCM(Map<String, String> data) {
        try {
            PostRepository postRepository = RepoFactory.getPostRepository(this);
            
            Post post = new Post(
                data.get("id"),
                data.get("title"),
                data.get("content"),
                data.get("communityId"),
                data.get("authorId"),
                Long.parseLong(data.get("timestamp"))
            );
            
            postRepository.insertPost(post);
        } catch (Exception e) {
            Log.e(TAG, "Error adding new post from FCM", e);
        }
    }

    private void deletePostFromFCM(Map<String, String> data) {
        try {
            PostRepository postRepository = RepoFactory.getPostRepository(this);
            String postId = data.get("id");
            
            if (postId != null) {
                postRepository.deletePostById(postId);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error deleting post from FCM", e);
        }
    }
}