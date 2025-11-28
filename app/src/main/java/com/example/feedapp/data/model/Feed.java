package com.example.feedapp.data.model;

public class Feed {
    private String title;
    private String content;

    public Feed(String title, String content) {
        this.title = title;
        this.content = content;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }
}