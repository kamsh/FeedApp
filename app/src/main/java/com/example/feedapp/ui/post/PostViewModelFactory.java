package com.example.feedapp.ui.post;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.example.feedapp.data.repository.PostRepository;

public class PostViewModelFactory implements ViewModelProvider.Factory {
    private PostRepository postRepository;

    public PostViewModelFactory(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(PostViewModel.class)) {
            return (T) new PostViewModel(postRepository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}