package com.example.feedapp.data.prefetch;

import android.content.Context;
import com.example.feedapp.data.model.Video;
import com.example.feedapp.ui.video.ExoPlayerPool;
import com.example.feedapp.data.cache.CacheManager;
import com.example.feedapp.data.cache.CacheReadWriteLayer;
import com.example.feedapp.metrics.MetricsEmitter;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PrefetchExecutor {
    private ExecutorService executor = Executors.newFixedThreadPool(3);
    private ConcurrentHashMap<String, Future<?>> activeTasks = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, ExoPlayer> prefetchPlayers = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Integer> playerPriorities = new ConcurrentHashMap<>();
    private ConcurrentHashMap<String, Boolean> degradedPrefetch = new ConcurrentHashMap<>();
    private PrefetchPlan currentPlan;
    private ExoPlayerPool playerPool;
    private CacheManager cacheManager;
    private CacheReadWriteLayer cacheLayer;

    public PrefetchExecutor(Context context, ExoPlayerPool playerPool) {
        this.playerPool = playerPool;
        this.cacheManager = CacheManager.getInstance(context); // Singleton for all media
        this.cacheLayer = new CacheReadWriteLayer(context, cacheManager);
    }
    
    public void updatePlan(PrefetchPlan newPlan) {
        if (shouldCancelTasks(newPlan)) {
            cancelAllTasks();
        }
        
        this.currentPlan = newPlan;
        startPrefetching(newPlan);
    }

    public void prefetchVideos(List<Video> videos, int startIndex) {
        if (currentPlan == null) return;

        // Check cache capacity before batch prefetch
        long totalEstimatedSize = currentPlan.itemsToFetch * getEstimatedVideoSize(currentPlan.quality);
        if (cacheManager.getCacheSize() + totalEstimatedSize > getCacheLimit()) {
            requestCacheSpace(totalEstimatedSize);
        }

        int endIndex = Math.min(startIndex + currentPlan.itemsToFetch, videos.size());
        
        for (int i = startIndex; i < endIndex; i++) {
            Video video = videos.get(i);
            if (!activeTasks.containsKey(video.id)) {
                Future<?> task = executor.submit(() -> prefetchVideo(video));
                activeTasks.put(video.id, task);
            }
        }
    }

    private void prefetchVideo(Video video) {
        try {
            // Request cache space before prefetching
            long estimatedSize = getEstimatedVideoSize(currentPlan.quality);
            requestCacheSpace(estimatedSize);
            
            ExoPlayer player = createPrefetchPlayer();
            if (player != null) {
                prefetchPlayers.put(video.id, player);
                
                String url = getVideoUrl(video, currentPlan.quality);
                MediaItem mediaItem = MediaItem.fromUri(url);
                
                // Use cache-enabled data source factory
                ProgressiveMediaSource mediaSource = new ProgressiveMediaSource.Factory(cacheLayer.getCacheDataSourceFactory())
                    .createMediaSource(mediaItem);
                
                player.setMediaSource(mediaSource);
                player.prepare();
                // ExoPlayer prefetches directly to cache with progressive buffering
            } else {
                // Pool exhausted - cancel low priority prefetch tasks
                cancelLowPriorityTasks();
            }
        } catch (Exception e) {
            MetricsEmitter.emitError("PrefetchExecutor", "VIDEO_PREFETCH_FAILED", e.getMessage());
        } finally {
            activeTasks.remove(video.id);
        }
    }

    private String getVideoUrl(Video video, PrefetchPlan.VideoQuality quality) {
        return video.videoUrl + "?quality=" + quality.resolution;
    }

    private boolean shouldCancelTasks(PrefetchPlan newPlan) {
        return currentPlan != null && 
               (newPlan.priority > currentPlan.priority || 
                newPlan.quality.ordinal() < currentPlan.quality.ordinal());
    }

    private void cancelAllTasks() {
        for (Future<?> task : activeTasks.values()) {
            task.cancel(true);
        }
        activeTasks.clear();
        
        // Return prefetch players to pool
        for (ExoPlayer player : prefetchPlayers.values()) {
            playerPool.returnPlayer(player);
        }
        prefetchPlayers.clear();
    }

    private void startPrefetching(PrefetchPlan plan) {
        // Prefetching will be triggered by prefetchVideos() calls from adapter
    }
    
    public void releasePrefetchedPlayer(String videoId) {
        ExoPlayer player = prefetchPlayers.remove(videoId);
        if (player != null) {
            playerPool.returnPlayer(player);
        }
    }
    
    public void cancelOutOfViewportPrefetch(List<Video> videos, int firstVisible, int lastVisible) {
        // Only cancel active downloads (not completed prefetched videos)
        for (String videoId : new ArrayList<>(activeTasks.keySet())) {
            boolean inViewport = false;
            for (int i = firstVisible; i <= lastVisible && i < videos.size(); i++) {
                if (videos.get(i).id.equals(videoId)) {
                    inViewport = true;
                    break;
                }
            }
            
            if (!inViewport) {
                Future<?> task = activeTasks.remove(videoId);
                if (task != null && !task.isDone()) {
                    task.cancel(true); // Only cancel if still downloading
                }
                // Keep prefetched players - don't return to pool
            }
        }
    }
    
    public ExoPlayer getPrefetchedPlayer(String videoId) {
        cacheLayer.recordAccess(videoId); // Track access for eviction policy
        return prefetchPlayers.remove(videoId); // Remove and return prefetched player
    }
    
    public boolean isVideoCached(String videoId) {
        return cacheLayer.isCached(videoId);
    }
    
    public void requestCacheSpace(long requiredSpace) {
        cacheManager.requestEviction(requiredSpace);
    }
    
    // Priority 1: Guarantee current playback gets a player
    public ExoPlayer getPlayerForCurrentVideo(String videoId) {
        ExoPlayer player = playerPool.getPlayer();
        if (player == null) {
            // Release low-priority prefetch players
            releaseLowPriorityPlayers();
            player = playerPool.getPlayer();
        }
        if (player != null) {
            playerPriorities.put(videoId, 0); // Highest priority
        }
        return player;
    }
    
    // Priority 2: Cancel/release low-priority prefetches
    private void releaseLowPriorityPlayers() {
        for (String videoId : new ArrayList<>(prefetchPlayers.keySet())) {
            Integer priority = playerPriorities.get(videoId);
            if (priority != null && priority > 1) { // Release prefetch players (priority > 1)
                ExoPlayer player = prefetchPlayers.remove(videoId);
                if (player != null) {
                    playerPool.returnPlayer(player);
                    playerPriorities.remove(videoId);
                }
            }
        }
    }
    
    // Priority 3: Degrade to metadata/thumbnail prefetch
    public void prefetchDegraded(Video video) {
        if (!degradedPrefetch.containsKey(video.id)) {
            executor.submit(() -> {
                // Fetch only metadata and thumbnail
                cacheLayer.prefetchThumbnail(video.thumbnailUrl);
                cacheLayer.prefetchMetadata(video.id);
                degradedPrefetch.put(video.id, true);
            });
        }
    }
    
    private void cancelLowPriorityTasks() {
        for (String videoId : new ArrayList<>(activeTasks.keySet())) {
            Integer priority = playerPriorities.get(videoId);
            if (priority == null || priority > 1) { // Cancel low priority tasks
                Future<?> task = activeTasks.get(videoId);
                if (task != null && !task.isDone()) {
                    task.cancel(true);
                    activeTasks.remove(videoId);
                }
            }
        }
    }
    
    private long getEstimatedVideoSize(PrefetchPlan.VideoQuality quality) {
        // Estimate video size based on quality (MB per minute)
        switch (quality) {
            case LOW: return 5 * 1024 * 1024; // 5MB
            case MEDIUM: return 15 * 1024 * 1024; // 15MB
            case HIGH: return 30 * 1024 * 1024; // 30MB
            case ULTRA: return 60 * 1024 * 1024; // 60MB
            default: return 15 * 1024 * 1024;
        }
    }
    
    private long getCacheLimit() {
        return 500 * 1024 * 1024; // 500MB cache limit
    }
    
    private ExoPlayer createPrefetchPlayer() {
        ExoPlayer player = playerPool.getPlayer();
        if (player == null) {
            // Create new player with progressive buffering for prefetch
            player = new ExoPlayer.Builder(cacheManager.getContext())
                .setLoadControl(ProgressiveBufferingStrategy.createAdaptiveLoadControl(isLowBandwidth()))
                .build();
        }
        return player;
    }
    
    private boolean isLowBandwidth() {
        return playerPool.getBandwidthEstimate() < 500000; // < 500 Kbps
    }
}