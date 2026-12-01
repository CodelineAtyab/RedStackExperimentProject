package com.reddesk.desk_api.model;

import com.reddesk.desk_api.enums.FeedbackType;

public class Feedback {

    public String id;
    public String message;
    public FeedbackType type;
    public String customerId;

    public Feedback() {
    }

    public Feedback(String id, String message, FeedbackType type, String customerId) {
        this.id = id;
        this.message = message;
        this.type = type;
        this.customerId = customerId;
    }
}