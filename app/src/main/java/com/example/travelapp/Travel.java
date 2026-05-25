package com.example.travelapp;

public class Travel {
    private Long id;
    private String title;
    private String location;
    private String content;
    private String imageUrl;

    public Travel() {}

    public Travel(String title, String location, String content, String imageUrl) {
        this.title = title;
        this.location = location;
        this.content = content;
        this.imageUrl = imageUrl;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}