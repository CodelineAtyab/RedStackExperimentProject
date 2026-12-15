package com.RedStack.DeskAPIs.dto;

import com.RedStack.DeskAPIs.enums.FeedbackType;

public class FeedbackUpdateRequest {
    public String comment;
    public FeedbackType type;
    public String customerId;

    public FeedbackUpdateRequest() {}

    public FeedbackUpdateRequest(String comment, FeedbackType type, String customerId) {
        this.comment = comment;
        this.type = type;
        this.customerId = customerId;
    }
}