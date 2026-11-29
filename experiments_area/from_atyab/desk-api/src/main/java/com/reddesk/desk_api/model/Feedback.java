package com.reddesk.desk_api.model;

import com.reddesk.desk_api.enums.FeedbackType;

import java.util.UUID;

public class Feedback {
    public Feedback(String comment, FeedbackType type, Customer belongsTo) {
        this.id = UUID.randomUUID().toString();
        this.comment = comment;
        this.type = type;
        this.byCustomer = belongsTo;
    }

    public String id;
    public String comment;
    public FeedbackType type;
    public Customer byCustomer;
}
