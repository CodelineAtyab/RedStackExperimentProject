package com.example.PractisingReadingRequest.model;

import com.example.PractisingReadingRequest.enums.FeedbackType;

public class Feedback {
    private String id;
    private String customerId;
    private String text;
    private FeedbackType type;

    public Feedback(String id, String customerId, String text, FeedbackType type) {
        this.id = id;
        this.customerId = customerId;
        this.text = text;
        this.type = type;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getText() { return text; }
    public FeedbackType getType() { return type; }
    public void setText(String text) { this.text = text; }
    public void setType(FeedbackType type) { this.type = type; }
}