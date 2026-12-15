package com.reddesk.desk_api.dto;

public class FeedbackResponse {

    public String feedbackId;
    public String message;
    public String customerId;
    public String messageType;

    public FeedbackResponse(String message, String customerId, String messageType) {
        this.message = message;
        this.customerId = customerId;
        this.messageType = messageType;
    }

    public FeedbackResponse setFeedbackId(String feedbackId) {
        this.feedbackId = feedbackId;
        return this;
    }
}