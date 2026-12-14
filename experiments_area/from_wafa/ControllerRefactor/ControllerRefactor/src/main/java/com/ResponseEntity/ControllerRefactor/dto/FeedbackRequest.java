package com.ResponseEntity.ControllerRefactor.dto;

import com.ResponseEntity.ControllerRefactor.enums.FeedbackType;

public class FeedbackRequest {

    public String customerId;
    public String message;
    public FeedbackType type;

    public FeedbackRequest() {
    }
}