package org.example.request;

import org.example.enums.FeedbackType;

// Body of POST /feedback. The customer id is NOT here: it comes from the X-Customer-Id header.
public class FeedbackRequest {

    private String message;
    private FeedbackType type;

    public FeedbackRequest() {
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public FeedbackType getType() { return type; }
    public void setType(FeedbackType type) { this.type = type; }
}