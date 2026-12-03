package com.redstack.employeeApi.dto;

import com.redstack.employeeApi.enums.FeedbackType;

public class FeedbackResponse {
    private String id;
    private String message;
    private String customerId;
    private FeedbackType type;
    private String statusMessage;

    public FeedbackResponse( String id, String message, String customerId, FeedbackType type,String statusMessage){
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.type = type;
        this.statusMessage = statusMessage;
    }

    public String getId() { return id; }
    public String getMessage() { return message; }
    public String getCustomerId() { return customerId; }
    public FeedbackType getType() { return type; }
    public String getStatusMessage() { return statusMessage; }

    public FeedbackResponse setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
        return this;
    }
}