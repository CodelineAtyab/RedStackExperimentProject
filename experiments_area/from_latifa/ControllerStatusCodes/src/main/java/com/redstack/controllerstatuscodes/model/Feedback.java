package com.redstack.controllerstatuscodes.model;

import com.redstack.controllerstatuscodes.enums.FeedbackType;

public class Feedback {

    private String id;
    private String comment;
    private FeedbackType type;
    private String belongsToId;

    public Feedback() {
    }

    public Feedback(String id, String comment, FeedbackType type, String belongsToId) {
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
}