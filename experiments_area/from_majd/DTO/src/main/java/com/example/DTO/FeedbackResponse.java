package com.example.DTO;

public class FeedbackResponse {
    public String feedbackId;
    public String message;
    public String statusMessage;

    public FeedbackResponse() {
    }

    public FeedbackResponse setFeedbackId(String id) {
        this.feedbackId = id;
        return this;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }

    public FeedbackResponse setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
        return this;
    }
}