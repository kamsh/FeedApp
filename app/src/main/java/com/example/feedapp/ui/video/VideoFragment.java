package com.example.feedapp.ui.video;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.feedapp.R;
import com.example.feedapp.RepoFactory;
import com.example.feedapp.data.repository.VideoRepository;
import com.example.feedapp.data.prefetch.PrefetchExecutor;
import com.example.feedapp.data.prefetch.DeviceStateProvider;
import com.example.feedapp.data.prefetch.AdaptivePrefetchStrategy;
import com.google.android.exoplayer2.ExoPlayer;
import java.util.ArrayList;
import java.util.List;

public class VideoFragment extends Fragment {
    private VideoViewModel videoViewModel;
    private VideoAdapter videoAdapter;
    private ExoPlayerPool playerPool;
    private PrefetchExecutor prefetchExecutor;
    private ViewportTracker viewportTracker;
    private DeviceStateProvider deviceStateProvider;
    private AdaptivePrefetchStrategy prefetchStrategy;
    private boolean isPrefetchingEnabled = true;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_video, container, false);
        
        playerPool = ExoPlayerPool.getInstance(getContext());
        prefetchExecutor = new PrefetchExecutor(getContext(), playerPool);
        setupPrefetchSystem();
        setupRecyclerView(view);
        setupViewModel();
        
        return view;
    }

    private void setupRecyclerView(View view) {
        RecyclerView recyclerView = view.findViewById(R.id.videoRecyclerView);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        
        videoAdapter = new VideoAdapter(playerPool, prefetchExecutor);
        videoAdapter.setOnVideoClickListener(video -> {
            videoViewModel.handleIntent(new VideoIntent.PlayVideo(video.id));
        });
        
        viewportTracker = new ViewportTracker(layoutManager, new ViewportTracker.ViewportCallback() {
            @Override
            public void onViewportChanged(int firstVisible, int lastVisible, int firstCompletelyVisible) {
                videoAdapter.onViewportChanged(firstVisible, lastVisible, firstCompletelyVisible);
                
                // Trigger pagination when near end
                int totalItems = videoAdapter.getItemCount();
                if (lastVisible >= totalItems - 3) { // Load more when 3 items from end
                    videoViewModel.handleIntent(new VideoIntent.LoadMoreVideos());
                }
                
                // Only prefetch if fragment is visible and prefetching is enabled
                if (isPrefetchingEnabled) {
                    PrefetchPlan plan = prefetchStrategy.getCurrentPlan();
                    if (plan != null) {
                        List<Video> videos = getCurrentVideos();
                        
                        // Cancel prefetch jobs for videos no longer in viewport
                        prefetchExecutor.cancelOutOfViewportPrefetch(videos, firstVisible, lastVisible);
                        
                        // Start prefetching for new viewport
                        int startIndex = firstCompletelyVisible >= 0 ? firstCompletelyVisible + 1 : firstVisible + 1;
                        prefetchExecutor.prefetchVideos(videos, startIndex);
                    }
                }
            }
            
            @Override
            public void onScrollSpeedChanged(float scrollSpeed) {
                deviceStateProvider.updateScrollSpeed(scrollSpeed);
            }
        });
        
        recyclerView.setAdapter(videoAdapter);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.addOnScrollListener(viewportTracker);
    }

    private void setupViewModel() {
        VideoRepository videoRepository = RepoFactory.getVideoRepository(getContext());
        VideoViewModelFactory factory = new VideoViewModelFactory(videoRepository);
        videoViewModel = new ViewModelProvider(this, factory).get(VideoViewModel.class);
        
        videoViewModel.state.observe(getViewLifecycleOwner(), state -> {
            if (state.videos != null) {
                videoAdapter.setVideos(state.videos);
            }
            // Handle loading, error states here
        });
        
        videoViewModel.handleIntent(new VideoIntent.LoadVideos());
    }
    
    private void setupPrefetchSystem() {
        deviceStateProvider = new DeviceStateProvider(getContext());
        prefetchStrategy = new AdaptivePrefetchStrategy();
        deviceStateProvider.startPolling(prefetchStrategy::onDeviceStateChanged);
    }
    
    private List<Video> getCurrentVideos() {
        VideoState currentState = videoViewModel.state.getValue();
        return currentState != null && currentState.videos != null ? currentState.videos : new ArrayList<>();
    }
    
    @Override
    public void onPause() {
        super.onPause();
        isPrefetchingEnabled = false;
        if (prefetchExecutor != null) {
            prefetchExecutor.cancelAllTasks();
        }
        if (deviceStateProvider != null) {
            deviceStateProvider.stopPolling();
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        isPrefetchingEnabled = true;
        if (deviceStateProvider != null) {
            deviceStateProvider.startPolling(prefetchStrategy::onDeviceStateChanged);
        }
    }
    
    @Override
    public void onDestroy() {
        super.onDestroy();
        isPrefetchingEnabled = false;
        if (videoAdapter != null) {
            videoAdapter.releaseAllPlayers();
        }
        if (prefetchExecutor != null) {
            prefetchExecutor.cancelAllTasks();
        }
        if (deviceStateProvider != null) {
            deviceStateProvider.stopPolling();
        }
    }
}