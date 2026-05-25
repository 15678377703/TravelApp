package com.example.travelapp;

public class Vlog {
    private Long id;
    private String title;
    private String videoUrl;
    private String description;
    private String coverImage;
    private int likes;

    public Vlog() {}

    public Vlog(String title, String videoUrl, String description, String coverImage) {
        this.title = title;
        this.videoUrl = videoUrl;
        this.description = description;
        this.coverImage = coverImage;
        this.likes = 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getVideoUrl() { return videoUrl; }
    public void setVideoUrl(String videoUrl) { this.videoUrl = videoUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }
}