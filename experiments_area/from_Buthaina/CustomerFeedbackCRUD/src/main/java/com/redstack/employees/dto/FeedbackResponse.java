package com.redstack.employees.dto;

public class FeedbackResponse {

    public String id;
    public String message;
    public String customerId;
    public String statusMessage;

    public FeedbackResponse(String id, String message, String customerId) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
    }

    public FeedbackResponse setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
        return this;
    }
}