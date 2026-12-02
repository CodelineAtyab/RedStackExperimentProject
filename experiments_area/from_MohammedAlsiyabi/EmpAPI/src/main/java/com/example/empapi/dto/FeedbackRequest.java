package com.example.empapi.dto;

import com.example.empapi.enums.FeedbackType;

public class FeedbackRequest {
    public String text;
    public Integer rating;
    public FeedbackType type;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String text, Integer rating, FeedbackType type) {
        this.text = text;
        this.rating = rating;
        this.type = type;
    }
}