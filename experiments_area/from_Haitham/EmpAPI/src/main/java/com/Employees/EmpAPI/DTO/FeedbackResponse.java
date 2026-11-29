package com.Employees.EmpAPI.DTO;

public class FeedbackResponse {
    public String message;
    public String customerId;
    public String id;

    public FeedbackResponse(String message, String customerId, String id) {
        this.message = message;
        this.customerId = customerId;
        this.id = id;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }

    public FeedbackResponse setCustomerId(String customerId) {
        this.customerId = customerId;
        return this;
    }

    public FeedbackResponse setId(String id) {
        this.id = id;
        return this;
    }
}
