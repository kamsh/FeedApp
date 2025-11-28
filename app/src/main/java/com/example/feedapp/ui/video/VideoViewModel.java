package com.example.feedapp.ui.video;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.example.feedapp.data.repository.VideoRepository;
import com.example.feedapp.data.model.Video;
import com.example.feedapp.ui.video.VideoReducer.VideoAction;
import java.util.List;

public class VideoViewModel extends ViewModel {
    private VideoRepository videoRepository;
    private MutableLiveData<VideoState> _state = new MutableLiveData<>(VideoState.initial());
    public LiveData<VideoState> state = _state;

    public VideoViewModel(VideoRepository videoRepository) {
        this.videoRepository = videoRepository;
    }

    public void handleIntent(VideoIntent intent) {
        if (intent instanceof VideoIntent.LoadVideos) {
            loadVideos();
        } else if (intent instanceof VideoIntent.LoadMoreVideos) {
            loadMoreVideos();
        } else if (intent instanceof VideoIntent.RefreshVideos) {
            refreshVideos();
        } else if (intent instanceof VideoIntent.LikeVideo) {
            likeVideo(((VideoIntent.LikeVideo) intent).videoId);
        } else if (intent instanceof VideoIntent.PlayVideo) {
            playVideo(((VideoIntent.PlayVideo) intent).videoId);
        }
    }

    private void loadVideos() {
        dispatch(new VideoAction.LoadingStarted());
        videoRepository.getAllVideos(videos -> {
            dispatch(new VideoAction.VideosLoaded(videos));
        });
    }

    private void loadMoreVideos() {
        dispatch(new VideoAction.LoadingStarted());
        videoRepository.getNextVideos(videos -> {
            dispatch(new VideoAction.VideosLoaded(videos));
        });
    }
    
    private void refreshVideos() {
        videoRepository.refreshVideos();
    }

    private void likeVideo(String videoId) {
        // Handle like logic
    }

    private void playVideo(String videoId) {
        dispatch(new VideoAction.VideoPlaying(videoId));
    }
    
    private void dispatch(VideoAction action) {
        VideoState currentState = _state.getValue();
        VideoState newState = VideoReducer.reduce(currentState, action);
        _state.setValue(newState);
    }
}