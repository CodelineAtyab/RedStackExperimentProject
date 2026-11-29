package com.redstack.EmployeesApi.dto;

public class FeedbackRequest {
    public String message;
    public String customerId;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String message, String customerId) {
        this.message = message;
        this.customerId = customerId;
    }
}
