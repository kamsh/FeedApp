package com.example.feedapp.ui.video;

import android.net.Uri;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.source.MediaSource;
import com.google.android.exoplayer2.source.dash.DashMediaSource;
import com.google.android.exoplayer2.source.hls.HlsMediaSource;
import com.google.android.exoplayer2.source.ProgressiveMediaSource;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;
import com.google.android.exoplayer2.upstream.HttpDataSource;

public class StreamingProtocolHandler {
    private final DataSource.Factory dataSourceFactory;
    
    public StreamingProtocolHandler() {
        this.dataSourceFactory = createDataSourceFactory();
    }
    
    private DataSource.Factory createDataSourceFactory() {
        return new DefaultHttpDataSource.Factory()
            .setConnectTimeoutMs(8000)
            .setReadTimeoutMs(8000)
            .setAllowCrossProtocolRedirects(true)
            .setUserAgent("FeedApp/1.0");
    }
    
    public MediaSource createMediaSource(String url) {
        Uri uri = Uri.parse(url);
        MediaItem mediaItem = MediaItem.fromUri(uri);
        
        String path = uri.getPath();
        if (path != null) {
            if (path.endsWith(".mpd")) {
                return createDashSource(mediaItem);
            } else if (path.endsWith(".m3u8")) {
                return createHlsSource(mediaItem);
            }
        }
        
        return createProgressiveSource(mediaItem);
    }
    
    private MediaSource createDashSource(MediaItem mediaItem) {
        return new DashMediaSource.Factory(dataSourceFactory)
            .setLoadErrorHandlingPolicy(new RetryLoadErrorHandlingPolicy())
            .createMediaSource(mediaItem);
    }
    
    private MediaSource createHlsSource(MediaItem mediaItem) {
        return new HlsMediaSource.Factory(dataSourceFactory)
            .setLoadErrorHandlingPolicy(new RetryLoadErrorHandlingPolicy())
            .createMediaSource(mediaItem);
    }
    
    private MediaSource createProgressiveSource(MediaItem mediaItem) {
        return new ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(mediaItem);
    }
    
    public boolean isAdaptiveStream(String url) {
        return url.endsWith(".mpd") || url.endsWith(".m3u8");
    }
}