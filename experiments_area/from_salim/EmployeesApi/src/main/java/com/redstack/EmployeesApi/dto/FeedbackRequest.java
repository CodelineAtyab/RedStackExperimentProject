package com.redstack.EmployeesApi.dto;

import com.redstack.EmployeesApi.enums.FeedbackType;

public class FeedbackRequest {
    public String message;
    public FeedbackType type;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String message, FeedbackType type) {
        this.message = message;
        this.type = type;
    }
}