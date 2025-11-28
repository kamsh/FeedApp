package com.example.feedapp.ui.community;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.feedapp.R;

public class CommunityFragment extends Fragment {
    private CommunityViewModel communityViewModel;
    private CommunityAdapter communityAdapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_feed, container, false);
        
        setupRecyclerView(view);
        setupViewModel();
        
        return view;
    }

    private void setupRecyclerView(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        communityAdapter = new CommunityAdapter();
        recyclerView.setAdapter(communityAdapter);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void setupViewModel() {
        communityViewModel = new ViewModelProvider(this).get(CommunityViewModel.class);
        communityViewModel.getCommunities().observe(getViewLifecycleOwner(), communities -> communityAdapter.setCommunities(communities));
        communityViewModel.loadCommunities();
    }
}