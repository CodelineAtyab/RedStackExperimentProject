package com.redstack.employees.dto;
import com.redstack.employees.enums.FeedbackType;
public class FeedbackUpdateRequest {

    private String message;
    private String customerId;

    public FeedbackUpdateRequest() {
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