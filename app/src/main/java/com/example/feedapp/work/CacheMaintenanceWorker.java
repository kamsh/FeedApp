package com.example.feedapp.work;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;
import com.example.feedapp.data.cache.CacheManager;
import com.example.feedapp.data.cache.CacheEvictionManager;

public class CacheMaintenanceWorker extends Worker {
    
    public CacheMaintenanceWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            CacheManager cacheManager = CacheManager.getInstance(getApplicationContext());
            CacheEvictionManager evictionManager = new CacheEvictionManager(cacheManager);
            
            // Remove expired TTL content and corrupted entries
            evictionManager.expireStaleContent();
            
            return Result.success();
        } catch (Exception e) {
            return Result.retry();
        }
    }
}