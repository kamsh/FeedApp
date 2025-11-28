package com.example.feedapp.ui.post;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import com.example.feedapp.R;
import com.example.feedapp.data.repository.RepoFactory;
import com.example.feedapp.data.model.Community;
import com.example.feedapp.data.repository.PostRepository;
import com.example.feedapp.data.repository.CommunityRepository;
import java.util.ArrayList;
import java.util.List;

public class PostCreationFragment extends Fragment {
    private PostCreationViewModel viewModel;
    private List<Community> communities = new ArrayList<>();

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_post_creation, container, false);
        
        EditText titleEditText = view.findViewById(R.id.titleEditText);
        EditText contentEditText = view.findViewById(R.id.contentEditText);
        Spinner communitySpinner = view.findViewById(R.id.communitySpinner);
        Button createButton = view.findViewById(R.id.createButton);
        
        setupViewModel();
        setupObservers(communitySpinner);
        
        createButton.setOnClickListener(v -> {
            String title = titleEditText.getText().toString().trim();
            String content = contentEditText.getText().toString().trim();
            Community selectedCommunity = (Community) communitySpinner.getSelectedItem();
            
            if (!title.isEmpty() && !content.isEmpty() && selectedCommunity != null) {
                viewModel.createPost(title, content, selectedCommunity.id);
                Navigation.findNavController(view).navigateUp();
            }
        });
        
        return view;
    }
    
    private void setupViewModel() {
        CommunityRepository communityRepository = RepoFactory.getCommunityRepository(getContext());
        PostRepository postRepository = RepoFactory.getPostRepository(getContext());
        PostCreationViewModelFactory factory = new PostCreationViewModelFactory(communityRepository, postRepository);
        viewModel = new ViewModelProvider(this, factory).get(PostCreationViewModel.class);
        viewModel.loadCommunities();
    }
    
    private void setupObservers(Spinner spinner) {
        viewModel.getCommunities().observe(getViewLifecycleOwner(), communities -> {
            this.communities = communities;
            ArrayAdapter<Community> adapter = new ArrayAdapter<>(getContext(), 
                android.R.layout.simple_spinner_item, communities);
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
        });
    }
}