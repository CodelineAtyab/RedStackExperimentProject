package com.redstack.customeridinheader.dto;


import com.redstack.customeridinheader.enums.FeedbackType;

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
