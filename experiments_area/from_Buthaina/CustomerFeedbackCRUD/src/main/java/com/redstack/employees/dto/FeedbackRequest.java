package com.redstack.employees.dto;

public class FeedbackRequest {

    private String message;
    private String customerId;

    public FeedbackRequest() {
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
}