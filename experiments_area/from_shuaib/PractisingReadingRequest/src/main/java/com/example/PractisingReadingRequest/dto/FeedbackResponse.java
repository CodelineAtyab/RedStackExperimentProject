package com.example.PractisingReadingRequest.dto;

import com.example.PractisingReadingRequest.enums.FeedbackType;

public class FeedbackResponse {
    public String id;
    public String comment;
    public FeedbackType type;
    public String belongsToId;
    public String message;

    public FeedbackResponse(String id, String comment, FeedbackType type, String belongsToId) {
        this.id = id;
        this.comment = comment;
        this.type = type;
        this.belongsToId = belongsToId;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}