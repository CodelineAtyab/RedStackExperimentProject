package com.redstack.customeridinheader.dto;

import com.redstack.customeridinheader.enums.FeedbackType;

public class FeedbackResponse {

    private String id;
    private String comment;
    private FeedbackType type;
    private String belongsToId;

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