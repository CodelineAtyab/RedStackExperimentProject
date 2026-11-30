package org.example;

public class FeedbackRequest {
    public String id;
    public String message;
    public String customerId;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String id, String message, String customerId) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
    }
}