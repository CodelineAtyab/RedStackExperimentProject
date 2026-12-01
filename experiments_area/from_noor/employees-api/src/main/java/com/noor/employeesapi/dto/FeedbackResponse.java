package com.noor.employeesapi.dto;

public class FeedbackResponse {

    private String id;
    private String customerId;
    private String message;
    private int rating;

    public FeedbackResponse() {
    }

    public FeedbackResponse setId(String id) {
        this.id = id;
        return this;
    }

    public FeedbackResponse setCustomerId(String customerId) {
        this.customerId = customerId;
        return this;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }

    public FeedbackResponse setRating(int rating) {
        this.rating = rating;
        return this;
    }

    public String getId() {
        return id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getMessage() {
        return message;
    }

    public int getRating() {
        return rating;
    }
}