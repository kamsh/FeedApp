package com.example.feedapp.ui.post;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.feedapp.data.repository.PostRepository;
import com.example.feedapp.data.model.Post;
import com.example.feedapp.data.model.Comment;
import com.example.feedapp.data.mock.MockDataProvider;
import java.util.ArrayList;
import java.util.List;

public class PostViewModel extends ViewModel {
    private MutableLiveData<List<Comment>> comments = new MutableLiveData<>();
    private MutableLiveData<Post> post = new MutableLiveData<>();
    private PostRepository postRepository;

    public PostViewModel(PostRepository postRepository) {
        this.postRepository = postRepository;
        loadMockComments();
    }

    public LiveData<List<Comment>> getComments() {
        return comments;
    }

    public LiveData<Post> getPost() {
        return post;
    }

    public void loadPost(String postId) {
        // Use executor to get posts synchronously for this specific use case
        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                java.util.List<Post> posts = postRepository.getAllPostsSync();
                for (Post p : posts) {
                    if (p.id.equals(postId)) {
                        post.postValue(p);
                        break;
                    }
                }
            } catch (Exception e) {
                // Handle error
            }
        });
    }

    private void loadMockComments() {
        List<Comment> mockComments = MockDataProvider.getMockComments();
        comments.setValue(mockComments);
    }
}