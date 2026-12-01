package org.example.response;

public class FeedbackResponse {

    public String id;
    public String message;
    public String customerId;
    public String status;   // named "status" because "message" is already the feedback text

    public FeedbackResponse(String id, String message, String customerId) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
    }

    public FeedbackResponse setStatus(String status) {
        this.status = status;
        return this;
    }
}