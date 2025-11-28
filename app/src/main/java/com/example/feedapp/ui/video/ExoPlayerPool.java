package com.example.feedapp.ui.video;

import android.content.Context;
import android.content.ComponentCallbacks2;
import android.content.res.Configuration;
import android.app.ActivityManager;
import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.MediaItem;
import com.google.android.exoplayer2.upstream.DefaultBandwidthMeter;
import com.google.android.exoplayer2.upstream.BandwidthMeter;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource;
import com.google.android.exoplayer2.upstream.cache.SimpleCache;
import com.google.android.exoplayer2.upstream.cache.LeastRecentlyUsedCacheEvictor;
import com.google.android.exoplayer2.upstream.cache.CacheDataSource;
import com.google.android.exoplayer2.database.StandaloneDatabaseProvider;
import com.google.android.exoplayer2.DefaultLoadControl;
import com.example.feedapp.data.prefetch.DeviceStateProvider;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.io.File;

public class ExoPlayerPool implements ComponentCallbacks2, AdaptiveResourceConfigurator.PoolSizeCallback {
    private static ExoPlayerPool instance;
    private BlockingQueue<ExoPlayer> availablePlayers = new LinkedBlockingQueue<>();
    private List<ExoPlayer> activePlayers = new ArrayList<>();
    private Context context;
    private BandwidthMeter bandwidthMeter;
    private AdaptiveBitrateManager abrManager;
    private StreamingProtocolHandler protocolHandler;
    private CdnEdgeSelector cdnSelector;
    private DeviceStateProvider deviceStateProvider;
    private AdaptiveResourceConfigurator resourceConfigurator;
    private EncryptedCache encryptedCache;
    private DataSource.Factory cacheDataSourceFactory;
    private LoaderManager loaderManager;
    private CacheReadWriteLayer cacheReadWriteLayer;
    private final int MAX_POOL_SIZE = 4;
    private final int MIN_POOL_SIZE = 1;
    private int currentTargetSize = MAX_POOL_SIZE;

    private ExoPlayerPool(Context context) {
        this.context = context.getApplicationContext();
        this.context.registerComponentCallbacks(this);
        setupBandwidthMeter();
        setupAdaptiveComponents();
        setupResourceMonitoring();
        setupLoaderManager();
        initializePlayers();
    }
    
    private void setupResourceMonitoring() {
        deviceStateProvider = new DeviceStateProvider(context);
        resourceConfigurator = new AdaptiveResourceConfigurator();
        resourceConfigurator.setPoolSizeCallback(this);
        deviceStateProvider.startPolling(resourceConfigurator);
    }
    
    private void setupBandwidthMeter() {
        bandwidthMeter = new DefaultBandwidthMeter.Builder(context)
            .setInitialBitrateEstimate(1000000) // 1 Mbps initial estimate
            .setSlidingWindowMaxWeight(2000) // Adaptive window
            .build();
    }

    public static synchronized ExoPlayerPool getInstance(Context context) {
        if (instance == null) {
            instance = new ExoPlayerPool(context);
        }
        return instance;
    }

    private void setupAdaptiveComponents() {
        abrManager = new AdaptiveBitrateManager(context, bandwidthMeter);
        protocolHandler = new StreamingProtocolHandler();
        cdnSelector = new CdnEdgeSelector(Arrays.asList(
            "cdn1.example.com", "cdn2.example.com", "cdn3.example.com"
        ));
        setupEncryptedCache();
    }
    
    private void setupLoaderManager() {
        // Initialize CacheReadWriteLayer with CacheManager
        CacheManager cacheManager = CacheManager.getInstance(context);
        cacheReadWriteLayer = new CacheReadWriteLayer(context, cacheManager);
        
        // Initialize LoaderManager with cache layer
        loaderManager = new LoaderManager(cacheReadWriteLayer);
    }
    
    private void setupEncryptedCache() {
        File cacheDir = new File(context.getCacheDir(), "encrypted_video_cache");
        SimpleCache simpleCache = new SimpleCache(
            cacheDir,
            new LeastRecentlyUsedCacheEvictor(100 * 1024 * 1024), // 100MB
            new StandaloneDatabaseProvider(context)
        );
        
        encryptedCache = new EncryptedCache(simpleCache);
        
        cacheDataSourceFactory = () -> new CacheDataSource(
            encryptedCache,
            new DefaultHttpDataSource.Factory().createDataSource(),
            CacheDataSource.FLAG_BLOCK_ON_CACHE | CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR
        );
    }
    
    private void initializePlayers() {
        for (int i = 0; i < currentTargetSize; i++) {
            createAndAddPlayer();
        }
    }

    public ExoPlayer getPlayer() {
        ExoPlayer player = availablePlayers.poll();
        if (player != null) {
            activePlayers.add(player);
        }
        return player;
    }

    public void returnPlayer(ExoPlayer player) {
        if (player != null) {
            player.stop();
            player.clearMediaItems();
            activePlayers.remove(player);
            availablePlayers.offer(player);
        }
    }

    public void releaseAll() {
        context.unregisterComponentCallbacks(this);
        if (deviceStateProvider != null) {
            deviceStateProvider.stopPolling();
        }
        if (encryptedCache != null) {
            encryptedCache.release();
        }
        if (loaderManager != null) {
            loaderManager.release();
        }
        
        while (!availablePlayers.isEmpty()) {
            ExoPlayer player = availablePlayers.poll();
            if (player != null) {
                player.release();
            }
        }
        
        for (ExoPlayer player : activePlayers) {
            player.release();
        }
        activePlayers.clear();
    }
    
    @Override
    public void adjustPoolSize(int targetSize) {
        currentTargetSize = Math.max(MIN_POOL_SIZE, Math.min(MAX_POOL_SIZE, targetSize));
        
        // Shrink pool if needed
        while (availablePlayers.size() > currentTargetSize) {
            ExoPlayer player = availablePlayers.poll();
            if (player != null) {
                player.release();
            }
        }
        
        // Expand pool if needed and resources allow
        while (availablePlayers.size() < currentTargetSize) {
            createAndAddPlayer();
        }
    }
    
    private void createAndAddPlayer() {
        CustomLoadControl loadControl = new CustomLoadControl();
            
        ExoPlayer player = new ExoPlayer.Builder(context)
            .setBandwidthMeter(bandwidthMeter)
            .setTrackSelector(abrManager.getTrackSelector())
            .setLoadControl(loadControl)
            .setMediaSourceFactory(new com.google.android.exoplayer2.source.DefaultMediaSourceFactory(cacheDataSourceFactory))
            .build();
        availablePlayers.offer(player);
    }
    
    @Override
    public void onTrimMemory(int level) {
        // Fallback for immediate memory pressure (AdaptiveResourceConfigurator handles primary logic)
        switch (level) {
            case ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL:
            case ComponentCallbacks2.TRIM_MEMORY_COMPLETE:
                adjustPoolSize(1);
                break;
            case ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW:
            case ComponentCallbacks2.TRIM_MEMORY_BACKGROUND:
                adjustPoolSize(2);
                break;
        }
    }
    
    @Override
    public void onConfigurationChanged(Configuration newConfig) {}
    
    @Override
    public void onLowMemory() {
        adjustPoolSize(MIN_POOL_SIZE);
    }
    
    public int getAvailablePlayerCount() {
        return availablePlayers.size();
    }
    
    public int getActivePlayerCount() {
        return activePlayers.size();
    }
    
    public int getCurrentTargetSize() {
        return currentTargetSize;
    }
    
    public long getBandwidthEstimate() {
        return bandwidthMeter.getBitrateEstimate();
    }
    
    public AdaptiveBitrateManager getAbrManager() {
        return abrManager;
    }
    
    public StreamingProtocolHandler getProtocolHandler() {
        return protocolHandler;
    }
    
    public CdnEdgeSelector getCdnSelector() {
        return cdnSelector;
    }
    
    public LoaderManager getLoaderManager() {
        return loaderManager;
    }
    
    public DataSource.Factory getCacheDataSourceFactory() {
        return cacheDataSourceFactory;
    }
}