package com.example.feedapp.ui.video;

import android.view.Choreographer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class UIThreadOptimizer {
    private static final int MAX_CONCURRENT_DECODERS = 3; // Active viewport + 1-2 next
    private ExecutorService backgroundExecutor = Executors.newFixedThreadPool(4);
    private AtomicInteger activeDecoders = new AtomicInteger(0);
    private Choreographer choreographer = Choreographer.getInstance();
    
    public void executeOffMainThread(Runnable task) {
        backgroundExecutor.execute(task);
    }
    
    public void executeFrameCritical(Runnable task) {
        choreographer.postFrameCallback(frameTimeNanos -> task.run());
    }
    
    public boolean canStartDecoding() {
        return activeDecoders.get() < MAX_CONCURRENT_DECODERS;
    }
    
    public void startDecoding() {
        activeDecoders.incrementAndGet();
    }
    
    public void stopDecoding() {
        activeDecoders.decrementAndGet();
    }
    
    public void release() {
        backgroundExecutor.shutdown();
    }
}