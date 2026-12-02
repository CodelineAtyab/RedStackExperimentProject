package com.redstack.EmployeesApi.dto;

import com.redstack.EmployeesApi.enums.FeedbackType;

public class FeedbackResponse {
    public String id;
    public String message;
    public String customerId;
    public String statusMessage;
    public String messageType;
    public FeedbackType type;

    public FeedbackResponse() {
    }

    public FeedbackResponse(String id, String message, String customerId, FeedbackType type) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.type = type;
    }

    public FeedbackResponse setStatusMessage(String statusMessage, String messageType) {
        this.statusMessage = statusMessage;
        this.messageType = messageType;
        return this;
    }
}