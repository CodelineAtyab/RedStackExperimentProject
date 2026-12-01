package com.example.empapi.model;

public class Feedback {
    private String id;
    private String customerId;
    private String text;
    private int rating;
    private boolean reviewed; // internal only, never part of the API

    public Feedback(String customerId, String text, int rating) {
        this.customerId = customerId;
        this.text = text;
        this.rating = rating;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomerId() { return customerId; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public boolean isReviewed() { return reviewed; }
    public void setReviewed(boolean reviewed) { this.reviewed = reviewed; }
}
