package com.example.ObjectChaining.model;

import com.example.ObjectChaining.enums.FeedbackType;

public class Feedback {

    private String id;
    private String message;
    private String customerId;
    private FeedbackType type;

    public Feedback() {
    }

    public Feedback(String id, String message, String customerId, FeedbackType type) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getCustomerId() {
        return customerId;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }
}