package com.example.DTOPractice.dto;

public class FeedbackResponse {
    public String id;
    public String customerId;
    public String text;
    public String message;

    public FeedbackResponse(String id, String customerId, String text) {
        this.id = id;
        this.customerId = customerId;
        this.text = text;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}