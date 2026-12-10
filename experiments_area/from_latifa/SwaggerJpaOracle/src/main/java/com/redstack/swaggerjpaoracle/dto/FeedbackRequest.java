package com.redstack.swaggerjpaoracle.dto;

import com.redstack.swaggerjpaoracle.enums.FeedbackType;

public class FeedbackRequest {

    private String comment;
    private FeedbackType type;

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
}