package com.example.EnumRefactorSpring.Security.dto;
import com.example.EnumRefactorSpring.Security.enums.FeedbackType;

public class FeedbackRequest {

    private String comment;
    private FeedbackType type;

    public FeedbackRequest() {
    }
    public FeedbackRequest(String comment, FeedbackType type) {
        this.comment = comment;
        this.type = type;
    }
    public String getComment() {
        return comment;
    }
    public FeedbackType getType() {
        return type;
    }
    public void setComment(String comment) {
        this.comment = comment;
    }
    public void setType(FeedbackType type) {
        this.type = type;
    }
}