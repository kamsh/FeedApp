package com.example.feedapp.domain.usecase;

import com.example.feedapp.data.model.Post;
import java.util.ArrayList;
import java.util.List;

public class GetPostsUseCase {
    
    public List<Post> execute() {
        List<Post> posts = new ArrayList<>();
        posts.add(new Post("1", "Post 1", "Content 1", "user1", "community1"));
        posts.add(new Post("2", "Post 2", "Content 2", "user2", "community2"));
        return posts;
    }
}