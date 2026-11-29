package com.abdullah.employees.dto;

public class FeedbackResponse {
    public final String id;
    public final String message;
    public final String customerId;

    public FeedbackResponse(String id, String message, String customerId) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
    }
}
