package com.example.feedapp.domain.usecase;

import com.example.feedapp.data.model.Community;
import java.util.ArrayList;
import java.util.List;

public class GetCommunityUseCase {
    
    public List<Community> execute() {
        List<Community> communities = new ArrayList<>();
        communities.add(new Community("1", "Community 1", "Description 1"));
        communities.add(new Community("2", "Community 2", "Description 2"));
        return communities;
    }
}