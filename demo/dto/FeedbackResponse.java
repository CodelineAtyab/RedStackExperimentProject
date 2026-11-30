package com.EmployeeManagement.demo.dto;

public class FeedbackResponse {

    private String id;
    private String message;
    private String customerId;

    public FeedbackResponse(String id, String message, String customerId) {
        this.id = id;
        this.message = message;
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
}