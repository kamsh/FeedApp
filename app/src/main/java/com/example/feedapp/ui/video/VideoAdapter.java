package com.example.feedapp.ui.video;

import android.view.LayoutInflater;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.feedapp.R;
import com.example.feedapp.data.model.Video;
import com.example.feedapp.data.prefetch.PrefetchExecutor;
import java.util.ArrayList;
import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {
    private List<Video> videos = new ArrayList<>();
    private OnVideoClickListener listener;
    private VideoSurfaceManager surfaceManager;
    private PrefetchExecutor prefetchExecutor;
    private ViewportTracker.ViewportCallback viewportCallback;
    private CacheManager cacheManager;
    private ScrollBasedPrefetchController scrollController;
    private UIThreadOptimizer uiOptimizer;

    public interface OnVideoClickListener {
        void onVideoClick(Video video);
    }

    private ExoPlayerPool playerPool;
    private LoaderManager loaderManager;
    
    public VideoAdapter(ExoPlayerPool playerPool, PrefetchExecutor prefetchExecutor, CacheManager cacheManager) {
        this.playerPool = playerPool;
        this.loaderManager = playerPool.getLoaderManager();
        this.cacheManager = cacheManager;
        this.surfaceManager = new VideoSurfaceManager(playerPool);
        this.prefetchExecutor = prefetchExecutor;
        this.scrollController = new ScrollBasedPrefetchController(prefetchExecutor);
        this.uiOptimizer = new UIThreadOptimizer();
    }
    
    public void setViewportCallback(ViewportTracker.ViewportCallback callback) {
        this.viewportCallback = callback;
    }
    
    public void setOnVideoClickListener(OnVideoClickListener listener) {
        this.listener = listener;
    }

    public void setVideos(List<Video> videos) {
        this.videos = videos;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_video, parent, false);
        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {
        Video video = videos.get(position);
        
        // Frame-critical: Surface attachment on next frame
        uiOptimizer.executeFrameCritical(() -> 
            surfaceManager.attachSurface(video.id, holder.surfaceView)
        );
        
        // Off main thread: Heavy prefetch decisions
        uiOptimizer.executeOffMainThread(() -> {
            if (uiOptimizer.canStartDecoding()) {
                uiOptimizer.startDecoding();
                // Prefetch logic handled off main thread
            }
        });
        
        holder.titleTextView.setText(video.title);
        holder.descriptionTextView.setText(video.description);
        holder.viewsTextView.setText(video.views + " views");
        holder.likesTextView.setText(video.likes + " likes");
        
        holder.itemView.setOnClickListener(v -> {
            cacheManager.markAsInUse(video.id);
            
            String optimalUrl = selectOptimalVideoUrl(video);
            
            // Load media in background using custom loader
            loaderManager.loadMedia(video.id, 
                android.net.Uri.parse(optimalUrl),
                playerPool.getCacheDataSourceFactory().createDataSource(),
                new LoaderManager.LoadCallback() {
                    @Override
                    public void onLoadComplete(String videoId, long bytesLoaded) {
                        surfaceManager.switchToVideo(videoId, optimalUrl);
                        playerPool.getAbrManager().updateBandwidthEstimate();
                    }
                    
                    @Override
                    public void onLoadCanceled(String videoId) {
                        // Handle cancellation
                    }
                    
                    @Override
                    public void onLoadError(String videoId, Exception error) {
                        // Fallback to direct playback
                        surfaceManager.switchToVideo(videoId, optimalUrl);
                    }
                });
            
            if (listener != null) {
                listener.onVideoClick(video);
            }
        });
    }

    @Override
    public int getItemCount() {
        return videos.size();
    }

    public void releaseAllPlayers() {
        surfaceManager.releaseAll();
        uiOptimizer.release();
        // Cancel any pending loads
        for (Video video : videos) {
            loaderManager.cancelLoad(video.id);
        }
    }
    
    private boolean isInViewport(int position) {
        // Simple check - can be enhanced with actual viewport tracking
        return position >= 0 && position < videos.size();
    }
    
    public void onViewportChanged(int firstVisible, int lastVisible, int firstCompletelyVisible) {
        // Frame-critical: Auto-play on next frame
        uiOptimizer.executeFrameCritical(() -> {
            if (firstCompletelyVisible >= 0 && firstCompletelyVisible < videos.size()) {
                Video video = videos.get(firstCompletelyVisible);
                String optimalUrl = selectOptimalVideoUrl(video);
                ExoPlayer prefetchedPlayer = prefetchExecutor.getPrefetchedPlayer(video.id);
                surfaceManager.switchToVideo(video.id, optimalUrl, prefetchedPlayer);
                
                // Update ABR metrics
                playerPool.getAbrManager().updateBandwidthEstimate();
            }
        });
        
        // Off main thread: Release players and manage decoding
        uiOptimizer.executeOffMainThread(() -> {
            for (int i = 0; i < videos.size(); i++) {
                if (i < firstVisible || i > lastVisible) {
                    Video video = videos.get(i);
                    cacheManager.markAsNotInUse(video.id);
                    surfaceManager.stopVideo(video.id);
                    uiOptimizer.stopDecoding();
                }
            }
        });
    }
    
    public void onScrollSpeedChanged(float scrollSpeed) {
        // Prevent overfetch on fast scroll
        scrollController.onScrollSpeedChanged(scrollSpeed, videos, 0, videos.size() - 1);
        
        // Update DeviceStateProvider with scroll speed
        if (viewportCallback != null) {
            // This will be handled by VideoFragment
        }
    }
    
    private String selectOptimalVideoUrl(Video video) {
        String baseUrl = video.getOptimalUrl();
        
        // Apply CDN edge selection
        String optimizedUrl = playerPool.getCdnSelector().selectOptimalEdge(baseUrl);
        
        return optimizedUrl;
    }
    
    static class VideoViewHolder extends RecyclerView.ViewHolder {
        SurfaceView surfaceView;
        TextView titleTextView;
        TextView descriptionTextView;
        TextView viewsTextView;
        TextView likesTextView;

        VideoViewHolder(View itemView) {
            super(itemView);
            surfaceView = itemView.findViewById(R.id.surfaceView);
            titleTextView = itemView.findViewById(R.id.videoTitleTextView);
            descriptionTextView = itemView.findViewById(R.id.videoDescriptionTextView);
            viewsTextView = itemView.findViewById(R.id.videoViewsTextView);
            likesTextView = itemView.findViewById(R.id.videoLikesTextView);
        }
    }
}