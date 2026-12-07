package com.redstack.controllerstatuscodes.dto;

import com.redstack.controllerstatuscodes.enums.FeedbackType;

public class FeedbackRequest {

    private String comment;
    private FeedbackType type;
    private String belongsToId;

    public FeedbackRequest() {
    }

    public FeedbackRequest(String comment, FeedbackType type, String belongsToId) {
        this.comment = comment;
        this.type = type;
        this.belongsToId = belongsToId;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }

    public String getBelongsToId() {
        return belongsToId;
    }

    public void setBelongsToId(String belongsToId) {
        this.belongsToId = belongsToId;
    }
}