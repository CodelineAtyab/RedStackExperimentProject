package com.example.ObjectChaining.dto;
public class FeedbackResponse {

    private String id;
    private String message;
    private String customerId;
    private String responseMessage;

    public FeedbackResponse(String id, String message, String customerId, String responseMessage) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.responseMessage = responseMessage;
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

    public String getResponseMessage() {
        return responseMessage;
    }

    public FeedbackResponse setResponseMessage(String responseMessage) {
        this.responseMessage = responseMessage;
        return this;
    }
}