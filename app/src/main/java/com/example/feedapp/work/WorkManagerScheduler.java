package com.example.feedapp.work;

import android.content.Context;
import androidx.work.Constraints;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import java.util.concurrent.TimeUnit;

public class WorkManagerScheduler {
    
    public static void scheduleBackgroundSync(Context context) {
        // High frequency for critical operations (likes, views, shares)
        Constraints constraints = new Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build();
            
        PeriodicWorkRequest backgroundSyncWork = new PeriodicWorkRequest.Builder(
            BackgroundSyncWorker.class, 15, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .build();
            
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "background_sync", ExistingPeriodicWorkPolicy.KEEP, backgroundSyncWork);
    }
    
    public static void schedulePeriodicSync(Context context) {
        // Medium frequency for general data sync
        Constraints constraints = new Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build();
            
        PeriodicWorkRequest syncWork = new PeriodicWorkRequest.Builder(
            SyncPostsWorker.class, 1, TimeUnit.HOURS)
        .setConstraints(constraints)
        .build();
        
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "periodic_sync", ExistingPeriodicWorkPolicy.KEEP, syncWork);
    }
    
    public static void scheduleCacheMaintenance(Context context) {
        Constraints constraints = new Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .setRequiresCharging(false)
            .build();
            
        PeriodicWorkRequest cacheMaintenanceWork = new PeriodicWorkRequest.Builder(
            CacheMaintenanceWorker.class, 6, TimeUnit.HOURS) // Every 6 hours
            .setConstraints(constraints)
            .build();
            
        WorkManager.getInstance(context).enqueue(cacheMaintenanceWork);
    }
    
    public static void scheduleAllWork(Context context) {
        scheduleBackgroundSync(context);
        schedulePeriodicSync(context);
        scheduleCacheMaintenance(context);
    }
}