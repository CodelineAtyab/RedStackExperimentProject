package org.example.response;

import org.example.enums.FeedbackType;

public class FeedbackResponse {

    public String id;
    public String message;
    public FeedbackType type;
    public String customerId;
    public String status;   // named "status" because "message" is already the feedback text

    public FeedbackResponse(String id, String message, FeedbackType type, String customerId) {
        this.id = id;
        this.message = message;
        this.type = type;
        this.customerId = customerId;
    }

    public FeedbackResponse setStatus(String status) {
        this.status = status;
        return this;
    }
}