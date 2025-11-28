package com.example.feedapp.data.mock;

import com.example.feedapp.data.model.Post;
import com.example.feedapp.data.model.Community;
import com.example.feedapp.data.model.Comment;
import java.util.ArrayList;
import java.util.List;

public class MockDataProvider {
    
    public static List<Post> getMockPosts() {
        List<Post> cloudPosts = new ArrayList<>();
        for (int i = 1; i <= 15; i++) {
            cloudPosts.add(new Post(
                "cloud_" + i,
                "Cloud Post " + i,
                "Fresh content from cloud post " + i + " with latest updates.",
                "user" + i,
                "community" + (i % 4 + 1)
            ));
        }
        return cloudPosts;
    }
    
    public static List<Community> getMockCommunities() {
        List<Community> communities = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            communities.add(new Community(
                "community" + i,
                "Community " + i,
                "Description for community " + i
            ));
        }
        return communities;
    }
    
    public static List<Comment> getMockComments() {
        List<Comment> comments = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            comments.add(new Comment(
                "comment_" + i,
                "cloud_" + (i % 5 + 1),
                "user" + i,
                "Great comment " + i + " on this post!"
            ));
        }
        return comments;
    }
    
    public static List<Video> getMockVideos() {
        return getMockVideos(0, 20); // Default: page 0, 20 items
    }
    
    public static List<Video> getMockVideos(int page, int pageSize) {
        List<Video> videos = new ArrayList<>();
        int startIndex = page * pageSize + 1;
        int endIndex = startIndex + pageSize;
        
        for (int i = startIndex; i < endIndex; i++) {
            videos.add(new Video(
                "video_" + i,
                "Amazing Video " + i,
                "Check out this incredible content! #viral #trending",
                "https://sample-videos.com/zip/10/mp4/SampleVideo_" + i + ".mp4",
                "https://sample-videos.com/zip/10/jpg/SampleJPGImage_" + i + ".jpg",
                "creator" + i,
                (i * 100) + (int)(Math.random() * 500),
                (i * 1000) + (int)(Math.random() * 5000)
            ));
        }
        return videos;
    }
}