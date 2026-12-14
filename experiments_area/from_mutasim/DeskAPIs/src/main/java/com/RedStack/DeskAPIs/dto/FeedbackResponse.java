package com.RedStack.DeskAPIs.dto;

import com.RedStack.DeskAPIs.enums.FeedbackType;

public class FeedbackResponse {
    public String id;
    public String customerId;
    public String comment;
    public FeedbackType type;
    public String message;
    public String messageType;

    public FeedbackResponse(String id, String customerId, String comment, FeedbackType type) {
        this.id = id;
        this.customerId = customerId;
        this.comment = comment;
        this.type = type;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }

    public FeedbackResponse setMessageType(String messageType) {
        this.messageType = messageType;
        return this;
    }
}
