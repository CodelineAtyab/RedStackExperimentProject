package com.redstack.feedbackcrudcustomerlink.dto;

public class FeedbackResponse {
    private String id;
    private String message;
    private String customerId;
    private String messageType;

    public FeedbackResponse() {
    }

    public FeedbackResponse(String id, String message, String customerId, String messageType) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.messageType = messageType;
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
