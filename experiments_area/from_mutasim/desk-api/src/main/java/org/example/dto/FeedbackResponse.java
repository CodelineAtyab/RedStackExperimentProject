package org.example.dto;

public class FeedbackResponse {

    public String id;
    public String customerId;
    public String message;
    public String statusMessage;

    public FeedbackResponse(String id, String customerId, String message) {
        this.id = id;
        this.customerId = customerId;
        this.message = message;
    }

    public FeedbackResponse setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
        return this;
    }
}