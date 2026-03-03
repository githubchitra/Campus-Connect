package com.campusconnect.backend.model;

public class Question {
    private Long id;
    private String title;
    private String description;
    private Long userId;
    private int upvotes;
    // Add a transient answers field for in-memory answers
    private transient java.util.List<String> answers = new java.util.ArrayList<>();

    public Question() {
        this.upvotes = 0;
    }

    public Question(Long id, String title, String description, Long userId) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.userId = userId;
        this.upvotes = 0;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public int getUpvotes() {
        return upvotes;
    }

    public void setUpvotes(int upvotes) {
        this.upvotes = upvotes;
    }

    public java.util.List<String> getAnswers() {
        return answers;
    }

    public void setAnswers(java.util.List<String> answers) {
        this.answers = answers;
    }
} 