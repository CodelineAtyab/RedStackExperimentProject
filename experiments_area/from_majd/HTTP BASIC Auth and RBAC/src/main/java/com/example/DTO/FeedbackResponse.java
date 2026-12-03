
package com.example.DTO;

public class FeedbackResponse {
    public String feedbackId;
    public String message;
    public FeedbackType type;
    public String belongsToId;
    public String statusMessage;

    public FeedbackResponse() {
    }

    public FeedbackResponse setFeedbackId(String id) {
        this.feedbackId = id;
        return this;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }

    public FeedbackResponse setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
        return this;
    }

    public FeedbackResponse setType(FeedbackType type) {
        this.type = type;
        return this;
    }

    public FeedbackResponse setBelongsToId(String belongsToId) {
        this.belongsToId = belongsToId;
        return this;
    }
}
