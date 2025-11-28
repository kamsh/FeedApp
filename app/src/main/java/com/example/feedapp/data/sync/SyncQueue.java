package com.example.feedapp.data.sync;

import com.example.feedapp.data.local.dao.PostDao;
import com.example.feedapp.metrics.MetricsEmitter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.Comparator;

public class SyncQueue {
    private PriorityBlockingQueue<SyncOperation> urgentQueue;
    private PriorityBlockingQueue<SyncOperation> backgroundQueue;
    private ExecutorService urgentExecutor = Executors.newSingleThreadExecutor();
    private PostDao postDao;
    
    public SyncQueue(PostDao postDao) {
        this.postDao = postDao;
        this.urgentQueue = new PriorityBlockingQueue<>(10, 
            Comparator.comparing(op -> op.timestamp));
        this.backgroundQueue = new PriorityBlockingQueue<>(100, 
            Comparator.comparing(op -> op.timestamp));
        
        startUrgentProcessor();
    }
    
    public void enqueue(SyncOperation operation) {
        if (operation.priority == SyncOperation.SyncPriority.URGENT) {
            urgentQueue.offer(operation);
        } else {
            backgroundQueue.offer(operation);
            // Store in DB for WorkManager processing
            storeForBackgroundSync(operation);
        }
    }
    
    private void startUrgentProcessor() {
        urgentExecutor.execute(() -> {
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    SyncOperation operation = urgentQueue.take();
                    processUrgentOperation(operation);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    MetricsEmitter.emitError("SyncQueue", "URGENT_SYNC_FAILED", e.getMessage());
                }
            }
        });
    }
    
    private void processUrgentOperation(SyncOperation operation) {
        // Process immediately - UI waits for server ack
        // Make synchronous API call
        // Update local DB on success
    }
    
    private void storeForBackgroundSync(SyncOperation operation) {
        // Use same database with client update flags
        executor.execute(() -> {
            if ("post".equals(operation.entityType)) {
                // Mark existing post as needing sync
                Post post = postDao.getPostById(operation.entityId);
                if (post != null) {
                    post.needsSync = true;
                    post.syncOperation = operation.operation;
                    postDao.insertPost(post); // Update with sync flags
                }
            }
        });
    }
}