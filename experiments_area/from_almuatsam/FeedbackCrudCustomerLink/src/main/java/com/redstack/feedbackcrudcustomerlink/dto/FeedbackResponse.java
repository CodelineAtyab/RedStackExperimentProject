package com.redstack.feedbackcrudcustomerlink.dto;

import com.redstack.feedbackcrudcustomerlink.model.FeedbackType;

public class FeedbackResponse {
    private String id;
    private String message;
    private String customerId;
    private FeedbackType type;
    private String messageType;

    public FeedbackResponse() {
    }

    public FeedbackResponse(String id, String message, String customerId, FeedbackType type, String messageType) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.type = type;
        this.messageType = messageType;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setType(FeedbackType type) {
        this.type = type;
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

    public String getMessageType() {
        return messageType;
    }

    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }
}
