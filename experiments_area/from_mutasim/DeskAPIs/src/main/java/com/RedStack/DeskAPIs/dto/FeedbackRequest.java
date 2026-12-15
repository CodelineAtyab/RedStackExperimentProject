package com.RedStack.DeskAPIs.dto;

import com.RedStack.DeskAPIs.enums.FeedbackType;

public class FeedbackRequest {
    public String customerId;
    public String comment;
    public FeedbackType type;

    public FeedbackRequest() {}

    public FeedbackRequest(String customerId, String comment, FeedbackType type) {
        this.customerId = customerId;
        this.comment = comment;
        this.type = type;
    }
}
