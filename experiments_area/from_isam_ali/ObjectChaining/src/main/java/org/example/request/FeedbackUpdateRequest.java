package org.example.request;

import org.example.enums.FeedbackType;

// Body of PUT /feedback/{id}. It still carries the customerId.
public class FeedbackUpdateRequest {

    private String message;
    private FeedbackType type;
    private String customerId;

    public FeedbackUpdateRequest() {
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public FeedbackType getType() { return type; }
    public void setType(FeedbackType type) { this.type = type; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
}