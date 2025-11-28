package com.example.feedapp.data.local.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import static androidx.room.OnConflictStrategy.*;
import com.example.feedapp.data.model.Video;
import java.util.List;

@Dao
public interface VideoDao {
    @Query("SELECT * FROM videos")
    LiveData<List<Video>> getAllVideos();
    
    @Query("SELECT * FROM videos")
    List<Video> getAllVideosSync();
    
    @Insert
    void insertVideo(Video video);
    
    @Insert(onConflict = REPLACE)
    void insertAll(List<Video> videos);
    
    @Delete
    void deleteVideo(Video video);
}