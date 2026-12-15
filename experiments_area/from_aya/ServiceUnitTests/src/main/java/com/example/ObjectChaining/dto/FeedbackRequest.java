package com.example.ObjectChaining.dto;

public class FeedbackRequest {

    private String message;
    private String customerId;

    public FeedbackRequest() {

    }
    public FeedbackRequest(String message, String customerId) {
        this.message = message;
        this.customerId = customerId;
    }
    public String getMessage() {
        return message;
    }
    public String getCustomerId() {
        return customerId;
    }
    public void setMessage(String message) {
        this.message = message;
    }
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
}