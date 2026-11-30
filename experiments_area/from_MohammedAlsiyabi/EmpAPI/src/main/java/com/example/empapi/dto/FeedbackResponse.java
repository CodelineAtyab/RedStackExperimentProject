package com.example.empapi.dto;

/** Outgoing JSON for feedback. */
public class FeedbackResponse {
    public String id;
    public String customerId;
    public String text;
    public int rating;
    public String message;

    public FeedbackResponse(String id, String customerId, String text, int rating) {
        this.id = id;
        this.customerId = customerId;
        this.text = text;
        this.rating = rating;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}
