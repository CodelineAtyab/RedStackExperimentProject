package com.RedStack.DeskAPIs.model;

import com.RedStack.DeskAPIs.enums.FeedbackType;

public class Feedback {
    public String id;
    public String customerId;
    public String comment;
    public FeedbackType type;

    public Feedback(String id, String customerId, String comment, FeedbackType type) {
        this.id = id;
        this.customerId = customerId;
        this.comment = comment;
        this.type = type;
    }
}
