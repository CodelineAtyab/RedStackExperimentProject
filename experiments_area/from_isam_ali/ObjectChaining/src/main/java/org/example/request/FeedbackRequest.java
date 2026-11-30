package org.example.request;

// Body of POST /feedback. The customer id is NOT here: it comes from the X-Customer-Id header.
public class FeedbackRequest {

    private String message;

    public FeedbackRequest() {
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}