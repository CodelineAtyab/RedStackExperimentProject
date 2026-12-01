package com.redstack.EmployeesApi.dto;

public class FeedbackRequest {
    public String message;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String message) {
        this.message = message;
    }
}