package com.RedStack.DeskAPIs.dto;

import com.RedStack.DeskAPIs.enums.FeedbackType;

public class FeedbackRequest {
    public String comment;
    public FeedbackType type;

    public FeedbackRequest() {}

    public FeedbackRequest(String comment, FeedbackType type) {
        this.comment = comment;
        this.type = type;
    }
}