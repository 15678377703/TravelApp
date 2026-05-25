package com.example.travelapp;

public class Music {
    private Long id;
    private String title;
    private String artist;
    private String album;
    private String url;
    private String coverImage;

    public Music() {}

    public Music(String title, String artist, String album, String url, String coverImage) {
        this.title = title;
        this.artist = artist;
        this.album = album;
        this.url = url;
        this.coverImage = coverImage;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getCoverImage() { return coverImage; }
    public void setCoverImage(String coverImage) { this.coverImage = coverImage; }
}