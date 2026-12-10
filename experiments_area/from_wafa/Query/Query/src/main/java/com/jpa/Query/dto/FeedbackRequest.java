package com.jpa.Query.dto;

import com.jpa.Query.enums.FeedbackType;

public class FeedbackRequest {

    public String message;
    public FeedbackType type;

    public FeedbackRequest() {
    }
}