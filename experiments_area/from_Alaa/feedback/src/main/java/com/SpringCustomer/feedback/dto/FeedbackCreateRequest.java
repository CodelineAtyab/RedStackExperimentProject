package com.SpringCustomer.feedback.dto;

import com.SpringCustomer.feedback.enums.FeedbackType;

public class FeedbackCreateRequest {
    private String comment;
    private FeedbackType type;

    public void setComment(String comment){
        this.comment=comment;
    }

    public void setType(FeedbackType type){
        this.type = type;
    }

    public FeedbackType getType(){return type;}
    public String getComment(){return comment;}


}
