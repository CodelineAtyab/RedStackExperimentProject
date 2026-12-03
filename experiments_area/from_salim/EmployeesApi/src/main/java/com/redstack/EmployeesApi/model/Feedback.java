package com.redstack.EmployeesApi.model;

import com.redstack.EmployeesApi.enums.FeedbackType;

public class Feedback {
    public String id;
    public String message;
    public String customerId;
    public FeedbackType type;

    public Feedback() {
    }

    public Feedback(String id, String message, String customerId, FeedbackType type) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.type = type;
    }
}
