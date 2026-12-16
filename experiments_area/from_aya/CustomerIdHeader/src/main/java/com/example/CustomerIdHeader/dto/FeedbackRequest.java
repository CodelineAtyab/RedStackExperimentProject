package com.example.CustomerIdHeader.dto;

import com.example.CustomerIdHeader.enums.FeedbackType;
import com.fasterxml.jackson.annotation.JsonProperty;

public class FeedbackRequest {

    @JsonProperty("comment")
    private String message;

    private FeedbackType type;

    public FeedbackRequest() {}

    public String getMessage() {
        return message;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }
}