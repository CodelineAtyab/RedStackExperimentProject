package com.redstack.controllerstatuscodes.dto;

import com.redstack.controllerstatuscodes.enums.FeedbackType;

public class FeedbackResponse {

    private String id;
    private String comment;
    private FeedbackType type;
    private String belongsToId;
    private String message;

    public FeedbackResponse() {
    }

    public FeedbackResponse(String id, String comment, FeedbackType type, String belongsToId) {
        this.id = id;
        this.comment = comment;
        this.type = type;
        this.belongsToId = belongsToId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}