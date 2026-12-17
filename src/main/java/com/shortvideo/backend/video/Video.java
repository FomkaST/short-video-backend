package com.shortvideo.backend.video;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "videos")
public class Video {

    @Id
    private String id;

    private String author;
    private String description;
    private String videoUrl;
    private Instant createdAt = Instant.now();

    private List<String> likedBy = new ArrayList<>();
    private List<Comment> comments = new ArrayList<>();

    public Video() {}

    public Video(String author, String description, String videoUrl) {
        this.author = author;
        this.description = description;
        this.videoUrl = videoUrl;
    }

    public String getId() { return id; }
    public String getAuthor() { return author; }
    public String getDescription() { return description; }
    public String getVideoUrl() { return videoUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public List<String> getLikedBy() { return likedBy; }
    public List<Comment> getComments() { return comments; }
}
