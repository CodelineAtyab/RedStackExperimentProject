package org.example.request;

// Body of PUT /feedback/{id}. Not changed in #710, so it still carries the customerId.
public class FeedbackUpdateRequest {

    private String message;
    private String customerId;

    public FeedbackUpdateRequest() {
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }
}