package com.example.feedapp.ui.video;

import com.example.feedapp.data.model.Video;
import com.example.feedapp.metrics.MetricsEmitter;
import java.util.List;

public class VideoReducer {
    
    public static VideoState reduce(VideoState currentState, VideoAction action) {
        if (action instanceof VideoAction.LoadingStarted) {
            return currentState.loading();
        } else if (action instanceof VideoAction.VideosLoaded) {
            VideoAction.VideosLoaded videosLoaded = (VideoAction.VideosLoaded) action;
            return currentState.success(videosLoaded.videos);
        } else if (action instanceof VideoAction.LoadingFailed) {
            VideoAction.LoadingFailed failed = (VideoAction.LoadingFailed) action;
            MetricsEmitter.emitError("VideoReducer", "LOADING_FAILED", failed.error);
            return currentState.error(failed.error);
        } else if (action instanceof VideoAction.VideoPlaying) {
            VideoAction.VideoPlaying playing = (VideoAction.VideoPlaying) action;
            return currentState.playing(playing.videoId);
        }
        return currentState;
    }
    
    public static abstract class VideoAction {
        public static class LoadingStarted extends VideoAction {}
        public static class VideosLoaded extends VideoAction {
            public final List<Video> videos;
            public VideosLoaded(List<Video> videos) {
                this.videos = videos;
            }
        }
        public static class LoadingFailed extends VideoAction {
            public final String error;
            public LoadingFailed(String error) {
                this.error = error;
            }
        }
        public static class VideoPlaying extends VideoAction {
            public final String videoId;
            public VideoPlaying(String videoId) {
                this.videoId = videoId;
            }
        }
    }
}