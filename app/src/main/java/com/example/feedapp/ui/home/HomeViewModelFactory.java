package com.example.feedapp.ui.home;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import com.example.feedapp.data.repository.PostRepository;

public class HomeViewModelFactory implements ViewModelProvider.Factory {
    private PostRepository postRepository;

    public HomeViewModelFactory(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(HomeViewModel.class)) {
            return (T) new HomeViewModel(postRepository);
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}