package com.example.ObjectChaining.dto;

import com.example.ObjectChaining.enums.FeedbackType;

public class FeedbackRequest {
    private String message;
    private String customerId;
    private FeedbackType type;

    public FeedbackRequest() {}

    public FeedbackRequest(String message, String customerId, FeedbackType type) {
        this.message = message;
        this.customerId = customerId;
        this.type = type;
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