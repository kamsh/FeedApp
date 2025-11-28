package com.example.feedapp.ui.post;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.feedapp.data.model.Community;
import com.example.feedapp.data.model.Post;
import com.example.feedapp.data.repository.CommunityRepository;
import com.example.feedapp.data.repository.PostRepository;
import java.util.List;

public class PostCreationViewModel extends ViewModel {
    private CommunityRepository communityRepository;
    private PostRepository postRepository;
    private MutableLiveData<List<Community>> communities = new MutableLiveData<>();

    public PostCreationViewModel(CommunityRepository communityRepository, PostRepository postRepository) {
        this.communityRepository = communityRepository;
        this.postRepository = postRepository;
    }

    public LiveData<List<Community>> getCommunities() {
        return communities;
    }

    public void loadCommunities() {
        communityRepository.getAllCommunities(communities::postValue);
    }

    public void createPost(String title, String content, String communityId) {
        Post newPost = new Post(
            "user_" + System.currentTimeMillis(),
            title,
            content,
            "currentUser",
            communityId
        );
        postRepository.insertPost(newPost);
    }
}