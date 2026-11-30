package com.example.DTOPractice.dto;

import com.example.DTOPractice.enums.FeedbackType;

public class FeedbackResponse {
    public String id;
    public String customerId;
    public String text;
    public FeedbackType type;
    public String message;

    public FeedbackResponse(String id, String customerId, String text, FeedbackType type) {
        this.id = id;
        this.customerId = customerId;
        this.text = text;
        this.type = type;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}