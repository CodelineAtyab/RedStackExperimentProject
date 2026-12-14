package com.example.empapi.dto;

import com.example.empapi.enums.FeedbackType;

public class FeedbackResponse {
    public String id;
    public String customerId;
    public String text;
    public int rating;
    public FeedbackType type;
    public String message;

    public FeedbackResponse(String id, String customerId, String text, int rating, FeedbackType type) {
        this.id = id;
        this.customerId = customerId;
        this.text = text;
        this.rating = rating;
        this.type = type;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}