package com.example.feedapp.data.local.dao;

import androidx.room.*;
import com.example.feedapp.data.model.Community;
import java.util.List;

@Dao
public interface CommunityDao {
    @Query("SELECT * FROM communities")
    List<Community> getAllCommunities();
    
    @Insert
    void insertCommunity(Community community);
    
    @Delete
    void deleteCommunity(Community community);
    
    @Insert
    void insertAll(List<Community> communities);
}