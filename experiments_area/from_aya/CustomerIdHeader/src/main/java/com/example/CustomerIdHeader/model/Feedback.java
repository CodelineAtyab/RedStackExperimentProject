package com.example.CustomerIdHeader.model;

import com.example.CustomerIdHeader.enums.FeedbackType;

public class Feedback {

    private String id;
    private String message;
    private String customerId;

    public Feedback() {
    }

    public Feedback(String id, String message, String customerId) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;

    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;

    }


    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    private FeedbackType type;

    public FeedbackType getType() {
        return type;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }
}