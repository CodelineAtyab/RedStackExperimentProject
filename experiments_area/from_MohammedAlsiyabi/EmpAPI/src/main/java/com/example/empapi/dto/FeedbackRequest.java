package com.example.empapi.dto;

/** Incoming JSON for POST /feedback and PATCH /feedback/{id}. */
public class FeedbackRequest {
    public String customerId;
    public String text;
    public Integer rating; // Integer (not int) so a missing rating is null and we can answer 400

    public FeedbackRequest() {
    }

    public FeedbackRequest(String customerId, String text, Integer rating) {
        this.customerId = customerId;
        this.text = text;
        this.rating = rating;
    }
}
