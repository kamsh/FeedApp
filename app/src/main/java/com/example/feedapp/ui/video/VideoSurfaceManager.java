package com.example.feedapp.ui.video;

import android.view.SurfaceView;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.video.VideoSize;
import com.google.android.exoplayer2.video.VideoListener;
import java.util.HashMap;
import java.util.Map;

public class VideoSurfaceManager {
    private Map<String, SurfaceView> videoSurfaces = new HashMap<>();
    private ExoPlayerPool playerPool;
    private String currentPlayingVideoId;

    public VideoSurfaceManager(ExoPlayerPool playerPool) {
        this.playerPool = playerPool;
    }

    public void attachSurface(String videoId, SurfaceView surfaceView) {
        videoSurfaces.put(videoId, surfaceView);
    }

    public void switchToVideo(String videoId, String videoUrl, ExoPlayer prefetchedPlayer) {
        // Stop current playing video
        if (currentPlayingVideoId != null) {
            stopVideo(currentPlayingVideoId);
        }

        // Use prefetched player if available, otherwise get new one
        ExoPlayer player = prefetchedPlayer != null ? prefetchedPlayer : playerPool.getPlayer();
        SurfaceView surface = videoSurfaces.get(videoId);
        
        if (player != null && surface != null) {
            player.setVideoSurfaceView(surface);
            if (prefetchedPlayer == null) {
                // Use protocol handler for adaptive streaming
                MediaSource mediaSource = playerPool.getProtocolHandler().createMediaSource(videoUrl);
                player.setMediaSource(mediaSource);
                player.prepare();
            }
            player.play();
            currentPlayingVideoId = videoId;
        }
    }
    
    public void switchToVideo(String videoId, String videoUrl) {
        switchToVideo(videoId, videoUrl, null);
    }

    public void stopVideo(String videoId) {
        // Release when item scrolls off
        if (currentPlayingVideoId != null && currentPlayingVideoId.equals(videoId)) {
            ExoPlayer player = playerPool.getPlayer();
            if (player != null) {
                player.stop();
                player.clearVideoSurfaceView();
                playerPool.returnPlayer(player);
            }
            currentPlayingVideoId = null;
        }
    }

    public void releaseAll() {
        videoSurfaces.clear();
        currentPlayingVideoId = null;
    }
}