package com.example.feedapp.data.stream;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.feedapp.data.local.dao.PostDao;
import com.example.feedapp.data.local.dao.VideoDao;
import com.example.feedapp.data.model.Post;
import com.example.feedapp.data.model.Video;
import com.example.feedapp.metrics.MetricsEmitter;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChangeStreamRepository {
    private PostDao postDao;
    private VideoDao videoDao;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    private MutableLiveData<Boolean> isConnected = new MutableLiveData<>(false);
    
    public ChangeStreamRepository(PostDao postDao, VideoDao videoDao) {
        this.postDao = postDao;
        this.videoDao = videoDao;
    }
    
    public void processChangeEvent(ChangeEvent<?> event) {
        executor.execute(() -> {
            try {
                switch (event.type) {
                    case CREATED:
                        handleCreate(event);
                        break;
                    case UPDATED:
                        handleUpdate(event);
                        break;
                    case DELETED:
                        handleDelete(event);
                        break;
                }
            } catch (Exception e) {
                MetricsEmitter.emitError("ChangeStreamRepository", "CHANGE_PROCESSING_FAILED", e.getMessage());
            }
        });
    }
    
    private void handleCreate(ChangeEvent<?> event) {
        if (event.data instanceof Post) {
            postDao.insertPost((Post) event.data);
        } else if (event.data instanceof Video) {
            videoDao.insertVideo((Video) event.data);
        }
    }
    
    private void handleUpdate(ChangeEvent<?> event) {
        if (event.data instanceof Post) {
            postDao.insertPost((Post) event.data); // Room handles upsert
        } else if (event.data instanceof Video) {
            videoDao.insertVideo((Video) event.data);
        }
    }
    
    private void handleDelete(ChangeEvent<?> event) {
        if (event.data instanceof Post) {
            postDao.deletePost((Post) event.data);
        } else if (event.data instanceof Video) {
            videoDao.deleteVideo((Video) event.data);
        }
    }
    
    public LiveData<Boolean> getConnectionStatus() {
        return isConnected;
    }
}