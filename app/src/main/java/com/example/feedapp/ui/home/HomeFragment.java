package com.example.feedapp.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.example.feedapp.R;
import com.example.feedapp.data.repository.RepoFactory;
import com.example.feedapp.data.repository.PostRepository;
import com.example.feedapp.auth.AuthManager;

public class HomeFragment extends Fragment {
    private HomeViewModel homeViewModel;
    private FeedAdapter feedAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_feed, container, false);
        
        // Check authentication
        AuthManager authManager = AuthManager.getInstance(getContext());
        if (!authManager.isLoggedIn()) {
            Navigation.findNavController(view).navigate(R.id.loginFragment);
            return view;
        }
        
        setupRecyclerView(view);
        setupViewModel();
        setupFab(view);
        
        return view;
    }

    private void setupRecyclerView(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        feedAdapter = new FeedAdapter();
        feedAdapter.setOnPostClickListener(post -> {
            Bundle bundle = new Bundle();
            bundle.putString("postId", post.id);
            Navigation.findNavController(view).navigate(R.id.postDetailFragment, bundle);
        });
        
        feedAdapter.setOnPostDeleteListener(post -> homeViewModel.deletePost(post));
        recyclerView.setAdapter(feedAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new SwipeToDeleteCallback(feedAdapter, getContext()));
        itemTouchHelper.attachToRecyclerView(recyclerView);
    }
    
    private void setupFab(View view) {
        FloatingActionButton fab = view.findViewById(R.id.fabCreatePost);
        fab.setOnClickListener(v -> {
            Navigation.findNavController(view).navigate(R.id.postCreationFragment);
        });
    }

    private void setupViewModel() {
        PostRepository postRepository = RepoFactory.getPostRepository(getContext());
        HomeViewModelFactory factory = new HomeViewModelFactory(postRepository);
        homeViewModel = new ViewModelProvider(this, factory).get(HomeViewModel.class);
        homeViewModel.getFeeds().observe(getViewLifecycleOwner(), posts -> feedAdapter.setPosts(posts));
        homeViewModel.loadFeeds();
    }
}