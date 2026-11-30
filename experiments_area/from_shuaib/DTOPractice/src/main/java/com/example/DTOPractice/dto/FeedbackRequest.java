package com.example.DTOPractice.dto;

import com.example.DTOPractice.enums.FeedbackType;

public class FeedbackRequest {
    public String customerId;
    public String text;
    public FeedbackType type;

    public FeedbackRequest() { }
}