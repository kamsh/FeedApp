package com.example.feedapp.ui.video;

public abstract class VideoIntent {
    public static class LoadVideos extends VideoIntent {}
    public static class LoadMoreVideos extends VideoIntent {}
    public static class RefreshVideos extends VideoIntent {}
    public static class LikeVideo extends VideoIntent {
        public final String videoId;
        public LikeVideo(String videoId) {
            this.videoId = videoId;
        }
    }
    public static class PlayVideo extends VideoIntent {
        public final String videoId;
        public PlayVideo(String videoId) {
            this.videoId = videoId;
        }
    }
}