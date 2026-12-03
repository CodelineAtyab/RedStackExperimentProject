package com.redstack.employeeApi;

import com.redstack.employeeApi.enums.FeedbackType;

public class Feedback {
    private String id;
    private String comment;
    private FeedbackType type;
    private String customerId;

    public Feedback(){}

    public Feedback(String id, String comment,FeedbackType type, String customerId) {
        this.id = id;
        this.comment = comment;
        this.type = type;

        this.customerId = customerId;
    }

    public String getId() {return id;}
    public void setId(String id) {this.id = id;}

    public String getComment() {return comment;}
    public void setComment(String comment) {this.comment = comment;}

    public FeedbackType getType() {return type;}
    public void setType(FeedbackType type) {this.type = type;}

    public String getCustomerId() {return customerId;}
    public void setCustomerId(String customerId) {this.customerId = customerId;}


}
