package com.redstack.feedbackcrudcustomerlink.dto;

import com.redstack.feedbackcrudcustomerlink.model.FeedbackType;

public class FeedbackRequest {
    private String message;
    private String customerId;
    private FeedbackType type;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String message, String customerId, FeedbackType type) {
        this.message = message;
        this.customerId = customerId;
        this.type = type;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
}
