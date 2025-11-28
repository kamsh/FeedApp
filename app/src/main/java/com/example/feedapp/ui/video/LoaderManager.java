package com.example.feedapp.ui.video;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DataSpec;
import com.google.android.exoplayer2.upstream.Loader;
import com.example.feedapp.data.cache.CacheReadWriteLayer;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class LoaderManager {
    private final CustomLoader loader;
    private final CacheReadWriteLayer cacheLayer;
    private final Map<String, CustomLoader.MediaLoadable> activeLoads = new ConcurrentHashMap<>();
    
    public LoaderManager(CacheReadWriteLayer cacheLayer) {
        this.loader = new CustomLoader(Looper.getMainLooper());
        this.cacheLayer = cacheLayer;
    }
    
    public void loadMedia(String videoId, Uri uri, DataSource dataSource, LoadCallback callback) {
        // Check if already cached
        if (cacheLayer.isCached(videoId)) {
            callback.onLoadComplete(videoId, 0); // Already cached
            return;
        }
        
        DataSpec dataSpec = new DataSpec(uri);
        // Use cache-enabled DataSource from CacheReadWriteLayer
        DataSource cacheDataSource = cacheLayer.getCacheDataSourceFactory().createDataSource();
        CustomLoader.MediaLoadable loadable = new CustomLoader.MediaLoadable(cacheDataSource, dataSpec);
        
        activeLoads.put(videoId, loadable);
        
        loader.startLoading(loadable, new Loader.Callback<CustomLoader.MediaLoadable>() {
            @Override
            public void onLoadCompleted(CustomLoader.MediaLoadable loadable, long elapsedRealtimeMs, long loadDurationMs) {
                activeLoads.remove(videoId);
                // Record cache access for eviction management
                cacheLayer.recordAccess(videoId);
                // Video chunks are now cached via CacheDataSource
                callback.onLoadComplete(videoId, loadable.getBytesLoaded());
            }
            
            @Override
            public void onLoadCanceled(CustomLoader.MediaLoadable loadable, long elapsedRealtimeMs, long loadDurationMs, boolean released) {
                activeLoads.remove(videoId);
                callback.onLoadCanceled(videoId);
            }
            
            @Override
            public Loader.LoadErrorAction onLoadError(CustomLoader.MediaLoadable loadable, long elapsedRealtimeMs, long loadDurationMs, Exception error, int errorCount) {
                activeLoads.remove(videoId);
                callback.onLoadError(videoId, error);
                return Loader.DONT_RETRY;
            }
        }, 0);
    }
    
    public void cancelLoad(String videoId) {
        CustomLoader.MediaLoadable loadable = activeLoads.get(videoId);
        if (loadable != null) {
            loadable.cancelLoad();
            activeLoads.remove(videoId);
        }
    }
    
    public void release() {
        for (CustomLoader.MediaLoadable loadable : activeLoads.values()) {
            loadable.cancelLoad();
        }
        activeLoads.clear();
        loader.release();
    }
    
    public interface LoadCallback {
        void onLoadComplete(String videoId, long bytesLoaded);
        void onLoadCanceled(String videoId);
        void onLoadError(String videoId, Exception error);
    }
}