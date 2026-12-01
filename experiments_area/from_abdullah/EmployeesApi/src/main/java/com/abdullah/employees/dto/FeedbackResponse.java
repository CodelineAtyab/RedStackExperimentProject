package com.abdullah.employees.dto;

import com.abdullah.employees.FeedbackType;

public class FeedbackResponse {
    public final String id;
    public final String message;
    public final String customerId;

    public final FeedbackType type;

    public FeedbackResponse(String id, String message, String customerId, FeedbackType type) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.type = type;
    }
}
