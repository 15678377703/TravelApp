package com.example.travelapp;

public class Comment {
    private Long id;
    private Long vlogId;
    private String userName;
    private String content;
    private String createTime;

    public Comment() {}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getVlogId() {
        return vlogId;
    }

    public void setVlogId(Long vlogId) {
        this.vlogId = vlogId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}