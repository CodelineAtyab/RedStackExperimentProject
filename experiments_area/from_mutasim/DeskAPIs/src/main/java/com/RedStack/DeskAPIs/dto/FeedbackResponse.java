package com.RedStack.DeskAPIs.dto;

public class FeedbackResponse {

    public String id;
    public String customerId;
    public String comment;
    public String message;
    public String messageType;

    public FeedbackResponse(String id, String customerId, String comment) {
        this.id = id;
        this.customerId = customerId;
        this.comment = comment;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }

    public FeedbackResponse setMessageType(String messageType) {
        this.messageType = messageType;
        return this;
    }
}