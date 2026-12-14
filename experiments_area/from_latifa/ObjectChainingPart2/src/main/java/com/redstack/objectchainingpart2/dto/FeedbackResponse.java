package com.redstack.objectchainingpart2.dto;

public class FeedbackResponse {

    private String id;
    private String message;
    private String customerId;

    public FeedbackResponse() {
    }

    public FeedbackResponse(String id, String customerId) {
        this.id = id;
        this.customerId = customerId;
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getCustomerId() {
        return customerId;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}
