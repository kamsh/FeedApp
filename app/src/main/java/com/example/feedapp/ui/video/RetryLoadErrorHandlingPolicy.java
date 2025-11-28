package com.example.feedapp.ui.video;

import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.upstream.LoadErrorHandlingPolicy;
import com.google.android.exoplayer2.upstream.HttpDataSource;
import java.io.IOException;

public class RetryLoadErrorHandlingPolicy implements LoadErrorHandlingPolicy {
    private static final int MAX_RETRIES = 3;
    private static final long[] BACKOFF_DELAYS = {1000, 2000, 4000}; // Exponential backoff
    
    @Override
    public long getRetryDelayMsFor(LoadErrorInfo loadErrorInfo) {
        if (loadErrorInfo.errorCount > MAX_RETRIES) {
            return C.TIME_UNSET; // No more retries
        }
        
        IOException error = loadErrorInfo.exception;
        if (error instanceof HttpDataSource.HttpDataSourceException) {
            HttpDataSource.HttpDataSourceException httpError = (HttpDataSource.HttpDataSourceException) error;
            int responseCode = httpError.responseCode;
            
            // Retry on server errors and timeouts
            if (responseCode >= 500 || responseCode == 408 || responseCode == 429) {
                return BACKOFF_DELAYS[Math.min(loadErrorInfo.errorCount - 1, BACKOFF_DELAYS.length - 1)];
            }
        }
        
        // Retry on network errors
        if (error instanceof IOException) {
            return BACKOFF_DELAYS[Math.min(loadErrorInfo.errorCount - 1, BACKOFF_DELAYS.length - 1)];
        }
        
        return C.TIME_UNSET; // Don't retry for other errors
    }
    
    @Override
    public int getMinimumLoadableRetryCount(int dataType) {
        return dataType == C.DATA_TYPE_MEDIA_PROGRESSIVE_LIVE ? MAX_RETRIES : 0;
    }
}