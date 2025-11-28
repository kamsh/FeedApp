package com.example.feedapp.data.repository;

import androidx.lifecycle.LiveData;
import com.example.feedapp.utils.Logger;
import com.example.feedapp.data.local.dao.PostDao;
import com.example.feedapp.data.model.Post;
import com.example.feedapp.data.remote.RetrofitClient;
import com.example.feedapp.data.remote.api.PostApi;
import com.example.feedapp.data.mock.MockDataProvider;
import com.example.feedapp.auth.AuthorizationManager;
import com.example.feedapp.auth.Permission;
import com.example.feedapp.data.NetworkBoundResource;
import com.example.feedapp.data.Resource;
import com.example.feedapp.data.stream.ChangeStreamRepository;
import com.example.feedapp.data.stream.ChangeEvent;
import com.example.feedapp.data.sync.SyncQueue;
import com.example.feedapp.data.sync.SyncOperation;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PostRepository {
    private static final String TAG = "PostRepository";
    private PostDao postDao;
    private PostApi postApi;
    private ExecutorService executor = Executors.newFixedThreadPool(4);
    private static final int PREFETCH_THRESHOLD = 5; // Load more when 5 items left
    private boolean isLoading = false;
    private ChangeStreamRepository changeStreamRepository;
    private SyncQueue syncQueue;

    public PostRepository(PostDao postDao) {
        this.postDao = postDao;
        this.postApi = RetrofitClient.getClient().create(PostApi.class);
        // Initialize change stream for real-time updates
        this.changeStreamRepository = new ChangeStreamRepository(postDao, null);
        // Initialize dual sync queues
        this.syncQueue = new SyncQueue(postDao);
    }

    public LiveData<Resource<List<Post>>> getAllPosts() {
        Logger.d(TAG, "getAllPosts called");
        return new NetworkBoundResource<List<Post>, List<Post>>() {
            @Override
            protected LiveData<List<Post>> loadFromDb() {
                return postDao.getAllPosts();
            }

            @Override
            protected boolean shouldFetch(List<Post> data) {
                return data == null || data.isEmpty() || isDataStale(data);
            }

            @Override
            protected List<Post> createCall() {
                // This should be synchronous network call
                return MockDataProvider.getMockPosts();
            }

            @Override
            protected void saveCallResult(List<Post> posts) {
                // This runs on background thread - synchronous DB operation
                postDao.insertAll(posts);
                Logger.d(TAG, "Saved " + posts.size() + " posts to database");
            }
        }.asLiveData();
    }
    
    private boolean isDataStale(List<Post> data) {
        // Check if data is older than 5 minutes
        return System.currentTimeMillis() - getLastFetchTime() > 5 * 60 * 1000;
    }
    
    private long getLastFetchTime() {
        // Return last fetch timestamp from preferences or DB
        return 0; // Simplified - implement actual timestamp tracking
    }
    
    public List<Post> getAllPostsSync() {
        Logger.d(TAG, "getAllPostsSync called");
        return postDao.getAllPostsSync();
    }
    
    public void refreshPosts() {
        Logger.d(TAG, "refreshPosts called");
        executor.execute(() -> {
            try {
                List<Post> cloudPosts = MockDataProvider.getMockPosts();
                Logger.d(TAG, "Created " + cloudPosts.size() + " cloud posts");
                insertAll(cloudPosts);
            } catch (Exception e) {
                Logger.e(TAG, "Error in refreshPosts", e);
            }
        });
    }
    
    public interface PostCallback {
        void onResult(List<Post> posts);
    }

    public void insertPost(Post post) {
        if (!AuthorizationManager.getInstance().hasPermission(Permission.WRITE_POSTS)) {
            Logger.e(TAG, "Unauthorized: Cannot create post");
            return;
        }
        executor.execute(() -> postDao.insertPost(post));
    }
    
    public void insertAll(List<Post> posts) {
        executor.execute(() -> postDao.insertAll(posts));
    }

    public void deletePost(Post post) {
        if (!AuthorizationManager.getInstance().hasPermission(Permission.DELETE_POSTS)) {
            Logger.e(TAG, "Unauthorized: Cannot delete post");
            return;
        }
        executor.execute(() -> postDao.deletePost(post));
    }
    
    // Internal method to check data count and auto-fetch
    private void checkAndAutoFetch(int currentDataSize) {
        if (!isLoading && currentDataSize <= PREFETCH_THRESHOLD) {
            loadMorePosts();
        }
    }
    
    private void loadMorePosts() {
        if (isLoading) return;
        
        isLoading = true;
        Logger.d(TAG, "Loading more posts from network");
        
        executor.execute(() -> {
            try {
                List<Post> newPosts = MockDataProvider.getMockPosts();
                insertAll(newPosts);
            } catch (Exception e) {
                Logger.e(TAG, "Error loading more posts", e);
            } finally {
                isLoading = false;
            }
        });
    }
    
    // Immediate sync - UI waits for server ack
    public void createPostUrgent(Post post) {
        SyncOperation operation = new SyncOperation(
            post.id, 
            SyncOperation.SyncPriority.URGENT,
            "post", 
            post.id, 
            "CREATE", 
            post.toString()
        );
        syncQueue.enqueue(operation);
    }
    
    // Deferred sync - WorkManager handles later
    public void likePostDeferred(String postId) {
        SyncOperation operation = new SyncOperation(
            postId + "_like", 
            SyncOperation.SyncPriority.BACKGROUND,
            "post", 
            postId, 
            "LIKE", 
            "{\"action\":\"like\"}"
        );
        syncQueue.enqueue(operation);
    }
    
    public void cleanup() {
        if (executor != null && !executor.isShutdown()) {
            executor.shutdown();
        }
    }
}