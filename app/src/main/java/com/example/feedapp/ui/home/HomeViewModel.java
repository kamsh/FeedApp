package com.example.feedapp.ui.home;

import com.example.feedapp.utils.Logger;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;
import com.example.feedapp.data.repository.PostRepository;
import com.example.feedapp.data.model.Post;
import com.example.feedapp.data.Resource;
import java.util.ArrayList;
import java.util.List;

public class HomeViewModel extends ViewModel {
    private static final String TAG = "HomeViewModel";
    private MutableLiveData<List<Post>> feeds = new MutableLiveData<>();
    private PostRepository postRepository;

    public HomeViewModel(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public LiveData<List<Post>> getFeeds() {
        return Transformations.map(postRepository.getAllPosts(), resource -> {
            if (resource != null && resource.data != null) {
                return resource.data;
            }
            return new ArrayList<>();
        });
    }
    
    public LiveData<Resource<List<Post>>> getFeedsWithStatus() {
        return postRepository.getAllPosts();
    }

    public void loadFeeds() {
        Logger.d(TAG, "loadFeeds called - NetworkBoundResource handles this automatically");
        // NetworkBoundResource automatically handles loading from DB and network
    }
    
    public void deletePost(Post post) {
        Logger.d(TAG, "deletePost called for: " + post.id);
        postRepository.deletePost(post);
    }
}