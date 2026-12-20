package com.redstack.employees.dto;

import com.redstack.employees.enums.FeedbackType;

public class FeedbackResponse {

    public String id;
    public String message;
    public String customerId;
    public String statusMessage;
    public FeedbackType type;

    // Previous constructor
    public FeedbackResponse(String id, String message,
                            String customerId) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
    }

    // New constructor
    public FeedbackResponse(String id, String message,
                            String customerId, FeedbackType type) {
        this(id, message, customerId);
        this.type = type;
    }

    public String getComment() {
        return message;
    }

    public String getBelongsToId() {
        return customerId;
    }

    public FeedbackResponse setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
        return this;
    }
}