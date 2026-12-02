package com.criminal.launcher.services.model;

public class NewsNews {
    private int id;
    private String imageUrl;

    public NewsNews(int id, String imageUrl) {
        this.id = id;
        this.imageUrl = imageUrl;
    }

    public int getId() { return id; }
    public String getImageUrl() { return imageUrl; }
}
