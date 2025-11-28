package com.example.feedapp.ui.video;

import com.example.feedapp.data.model.Video;
import java.util.ArrayList;
import java.util.List;

public class VideoState {
    public final boolean isLoading;
    public final List<Video> videos;
    public final String error;
    public final String currentPlayingVideoId;

    public VideoState(boolean isLoading, List<Video> videos, String error, String currentPlayingVideoId) {
        this.isLoading = isLoading;
        this.videos = videos;
        this.error = error;
        this.currentPlayingVideoId = currentPlayingVideoId;
    }

    public static VideoState initial() {
        return new VideoState(false, null, null, null);
    }

    public VideoState loading() {
        return new VideoState(true, videos, null, currentPlayingVideoId);
    }

    public VideoState success(List<Video> videos) {
        return new VideoState(false, videos, null, currentPlayingVideoId);
    }
    
    public VideoState appendVideos(List<Video> newVideos) {
        List<Video> allVideos = new ArrayList<>();
        if (videos != null) {
            allVideos.addAll(videos);
        }
        allVideos.addAll(newVideos);
        return new VideoState(false, allVideos, null, currentPlayingVideoId);
    }

    public VideoState error(String error) {
        return new VideoState(false, videos, error, currentPlayingVideoId);
    }

    public VideoState playing(String videoId) {
        return new VideoState(isLoading, videos, error, videoId);
    }
}