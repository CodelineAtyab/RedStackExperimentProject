package com.example.empapi.model;

import com.example.empapi.enums.FeedbackType;

public class Feedback {
    private String id;
    private String customerId;
    private String text;
    private int rating;
    private FeedbackType type;
    private boolean reviewed;

    public Feedback(String customerId, String text, int rating, FeedbackType type) {
        this.customerId = customerId;
        this.text = text;
        this.rating = rating;
        this.type = type;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomerId() { return customerId; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public FeedbackType getType() { return type; }
    public void setType(FeedbackType type) { this.type = type; }
    public boolean isReviewed() { return reviewed; }
    public void setReviewed(boolean reviewed) { this.reviewed = reviewed; }
}