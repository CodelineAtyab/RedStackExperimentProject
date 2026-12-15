package com.SpringCustomer.feedback.dto;

public class FeedbackRequest {

    private String name;
    private String message;

    // Setters
    public void setName(String name) {
        this.name = name;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    // Getters
    public String getMessage() {
        return this.message;
    }

    public String getName() {
        return this.name;
    }
}