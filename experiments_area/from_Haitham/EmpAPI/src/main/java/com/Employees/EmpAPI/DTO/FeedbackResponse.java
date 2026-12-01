package com.Employees.EmpAPI.DTO;

import com.Employees.EmpAPI.enums.FeedbackType;

public class FeedbackResponse {
    public String message;
    public String customerId;
    public String id;
    public FeedbackType type;

    public FeedbackResponse(String message,FeedbackType type, String customerId, String id) {
        this.message = message;
        this.customerId = customerId;
        this.id = id;
        this.type = type;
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

    public FeedbackResponse setType(FeedbackType type) {
        this.type = type;
        return this;
    }
}
