package org.example.dto;

public class FeedbackRequest {

    public String customerId;
    public String message;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String customerId, String message) {
        this.customerId = customerId;
        this.message = message;
    }
}