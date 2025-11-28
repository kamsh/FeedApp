package com.example.feedapp.ui.post;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.feedapp.R;
import com.example.feedapp.data.repository.RepoFactory;
import com.example.feedapp.data.repository.PostRepository;

public class PostDetailFragment extends Fragment {
    private PostViewModel postViewModel;
    private CommentAdapter commentAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_post_detail, container, false);
        
        setupRecyclerView(view);
        setupViewModel(view);
        
        return view;
    }

    private void setupRecyclerView(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.commentsRecyclerView);
        commentAdapter = new CommentAdapter();
        recyclerView.setAdapter(commentAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void setupViewModel(View view) {
        String postId = getArguments() != null ? getArguments().getString("postId") : "1";
        
        PostRepository postRepository = RepoFactory.getPostRepository(getContext());
        PostViewModelFactory factory = new PostViewModelFactory(postRepository);
        postViewModel = new ViewModelProvider(this, factory).get(PostViewModel.class);
        
        postViewModel.getPost().observe(getViewLifecycleOwner(), post -> {
            if (post != null) {
                TextView communityTextView = view.findViewById(R.id.postCommunityTextView);
                TextView titleTextView = view.findViewById(R.id.postTitleTextView);
                TextView contentTextView = view.findViewById(R.id.postContentTextView);
                
                communityTextView.setText(post.communityId);
                titleTextView.setText(post.title);
                contentTextView.setText(post.content);
            }
        });
        
        postViewModel.getComments().observe(getViewLifecycleOwner(), comments -> commentAdapter.setComments(comments));
        postViewModel.loadPost(postId);
    }
}