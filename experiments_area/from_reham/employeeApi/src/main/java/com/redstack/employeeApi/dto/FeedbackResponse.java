package com.redstack.employeeApi.dto;

public class FeedbackResponse {
    private String id;
    private String message;
    private String customerId;
    private String statusMessage;

    public FeedbackResponse(String id, String message, String customerId, String statusMessage) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.statusMessage = statusMessage;
    }

    public String getId() { return id; }
    public String getMessage() { return message; }
    public String getCustomerId() { return customerId; }
    public String getStatusMessage() { return statusMessage; }

    public FeedbackResponse setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
        return this;
    }
}