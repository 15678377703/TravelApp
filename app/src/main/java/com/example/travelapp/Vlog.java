package com.example.travelapp;

public class Vlog {
    private Long id;
    private String title;
    private String videoUrl;
    private String description;
    private String coverImage;
    private int likes = 0;
    private int collects = 0;  // 添加收藏字段
    private String createTime;
    private String updateTime;
    private boolean liked;
    private boolean collected;

    public Vlog() {}

    public Vlog(String title, String videoUrl, String description, String coverImage) {
        this.title = title;
        this.videoUrl = videoUrl;
        this.description = description;
        this.coverImage = coverImage;
        this.likes = 0;
        this.collects = 0;
    }

    // Getters and Setters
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

    // 添加收藏的 getter 和 setter
    public int getCollects() { return collects; }
    public void setCollects(int collects) { this.collects = collects; }

    public String getCreateTime() { return createTime; }
    public void setCreateTime(String createTime) { this.createTime = createTime; }

    public String getUpdateTime() { return updateTime; }
    public void setUpdateTime(String updateTime) { this.updateTime = updateTime; }

    public boolean isLiked() { return liked; }
    public void setLiked(boolean liked) { this.liked = liked; }

    public boolean isCollected() { return collected; }
    public void setCollected(boolean collected) { this.collected = collected; }
}