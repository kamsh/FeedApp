package com.example.feedapp.data.repository;

import com.example.feedapp.data.local.dao.CommunityDao;
import com.example.feedapp.data.model.Community;
import com.example.feedapp.data.mock.MockDataProvider;
import java.util.List;

public class CommunityRepository {
    private CommunityDao communityDao;
    private java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(2);

    public CommunityRepository(CommunityDao communityDao) {
        this.communityDao = communityDao;
    }

    public List<Community> getAllCommunities() {
        return communityDao.getAllCommunities();
    }
    
    public void getAllCommunities(CommunityCallback callback) {
        executor.execute(() -> {
            List<Community> communities = communityDao.getAllCommunities();
            if (communities.isEmpty()) {
                // Initialize with mock data if empty
                List<Community> mockCommunities = MockDataProvider.getMockCommunities();
                insertAll(mockCommunities);
                communities = mockCommunities;
            }
            callback.onResult(communities);
        });
    }
    
    public interface CommunityCallback {
        void onResult(List<Community> communities);
    }

    public void insertCommunity(Community community) {
        communityDao.insertCommunity(community);
    }

    public void deleteCommunity(Community community) {
        communityDao.deleteCommunity(community);
    }
    
    public void insertAll(List<Community> communities) {
        communityDao.insertAll(communities);
    }
}