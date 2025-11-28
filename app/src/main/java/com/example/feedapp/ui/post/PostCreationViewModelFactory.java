package com.example.feedapp.ui.post;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.example.feedapp.data.repository.CommunityRepository;
import com.example.feedapp.data.repository.PostRepository;

public class PostCreationViewModelFactory implements ViewModelProvider.Factory {
    private CommunityRepository communityRepository;
    private PostRepository postRepository;

    public PostCreationViewModelFactory(CommunityRepository communityRepository, PostRepository postRepository) {
        this.communityRepository = communityRepository;
        this.postRepository = postRepository;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(PostCreationViewModel.class)) {
            return (T) new PostCreationViewModel(communityRepository, postRepository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}