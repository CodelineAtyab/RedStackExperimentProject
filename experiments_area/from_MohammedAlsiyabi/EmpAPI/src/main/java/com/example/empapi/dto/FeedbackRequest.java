package com.example.empapi.dto;

/** Incoming JSON for POST /feedback. */
public class FeedbackRequest {
    public String customerId;
    public String text;
    public int rating;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String customerId, String text, int rating) {
        this.customerId = customerId;
        this.text = text;
        this.rating = rating;
    }
}
