package com.example.feedapp.data.repository;

import androidx.lifecycle.LiveData;
import com.example.feedapp.data.local.dao.VideoDao;
import com.example.feedapp.data.model.Video;
import com.example.feedapp.data.mock.MockDataProvider;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VideoRepository {
    private VideoDao videoDao;
    private ExecutorService executor = Executors.newFixedThreadPool(2);
    private int currentPage = 0;
    private static final int PAGE_SIZE = 10;
    private static final int PREFETCH_THRESHOLD = 5;
    private boolean isLoading = false;

    public VideoRepository(VideoDao videoDao) {
        this.videoDao = videoDao;
    }

    public void getAllVideos(VideoCallback callback) {
        executor.execute(() -> {
            List<Video> videos = videoDao.getAllVideosSync();
            if (videos.isEmpty()) {
                List<Video> mockVideos = MockDataProvider.getMockVideos();
                insertAll(mockVideos);
                videos = mockVideos;
            }
            
            // Auto-fetch more if approaching end
            checkAndAutoFetch(videos.size());
            
            callback.onResult(videos);
        });
    }
    
    public void getNextVideos(VideoCallback callback) {
        executor.execute(() -> {
            currentPage++;
            List<Video> nextVideos = MockDataProvider.getMockVideos(currentPage, PAGE_SIZE);
            if (!nextVideos.isEmpty()) {
                insertAll(nextVideos);
            }
            callback.onResult(nextVideos);
        });
    }

    public void refreshVideos() {
        executor.execute(() -> {
            List<Video> mockVideos = MockDataProvider.getMockVideos();
            insertAll(mockVideos);
        });
    }

    public void insertAll(List<Video> videos) {
        executor.execute(() -> videoDao.insertAll(videos));
    }

    private void checkAndAutoFetch(int currentDataSize) {
        if (!isLoading && currentDataSize <= PREFETCH_THRESHOLD) {
            isLoading = true;
            executor.execute(() -> {
                try {
                    currentPage++;
                    List<Video> nextVideos = MockDataProvider.getMockVideos(currentPage, PAGE_SIZE);
                    if (!nextVideos.isEmpty()) {
                        insertAll(nextVideos);
                    }
                } finally {
                    isLoading = false;
                }
            });
        }
    }
    
    public interface VideoCallback {
        void onResult(List<Video> videos);
    }
}