package com.ResponseEntity.ControllerRefactor.dto;

import com.ResponseEntity.ControllerRefactor.enums.FeedbackType;

public class FeedbackResponse {

    public String feedbackId;
    public String customerId;
    public String message;
    public String status;
    public FeedbackType type;

    public FeedbackResponse(String customerId, String message) {
        this.customerId = customerId;
        this.message = message;
    }

    public FeedbackResponse setFeedbackId(String feedbackId) {
        this.feedbackId = feedbackId;
        return this;
    }

    public FeedbackResponse setStatus(String status) {
        this.status = status;
        return this;
    }

    public FeedbackResponse setType(FeedbackType type) {
        this.type = type;
        return this;
    }
}