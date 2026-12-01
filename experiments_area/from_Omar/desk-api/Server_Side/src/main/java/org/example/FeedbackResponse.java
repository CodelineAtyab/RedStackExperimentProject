package org.example;

public class FeedbackResponse {
    public String id;
    public String message;
    public String customerId;
    public FeedbackType type;
    public String statusMessage;

    public FeedbackResponse() {
    }

    public FeedbackResponse(String id, String message, String customerId) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
    }

    public FeedbackResponse(String id, String message, String customerId, FeedbackType type) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.type = type;
    }

    public FeedbackResponse setType(FeedbackType type) {
        this.type = type;
        return this;
    }

    public FeedbackResponse setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
        return this;
    }
}