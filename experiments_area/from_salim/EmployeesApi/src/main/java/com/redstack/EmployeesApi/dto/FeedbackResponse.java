package com.redstack.EmployeesApi.dto;

public class FeedbackResponse {
    public String id;
    public String message;
    public String customerId;
    public String statusMessage;
    public String messageType;

    public FeedbackResponse() {
    }

    public FeedbackResponse(String id, String message, String customerId) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
    }

    public FeedbackResponse setStatusMessage(String statusMessage, String messageType) {
        this.statusMessage = statusMessage;
        this.messageType = messageType;
        return this;
    }
}
