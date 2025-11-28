package com.example.feedapp.ui.community;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import java.util.ArrayList;
import java.util.List;

public class CommunityViewModel extends ViewModel {
    private MutableLiveData<List<String>> communities = new MutableLiveData<>();

    public LiveData<List<String>> getCommunities() {
        return communities;
    }

    public void loadCommunities() {
        List<String> communityList = new ArrayList<>();
        communityList.add("Community 1");
        communityList.add("Community 2");
        communityList.add("Community 3");
        communities.setValue(communityList);
    }
}