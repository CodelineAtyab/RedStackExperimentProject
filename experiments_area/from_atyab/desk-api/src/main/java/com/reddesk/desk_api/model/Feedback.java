package com.reddesk.desk_api.model;

import java.util.UUID;

public class Feedback {

    public Feedback(String comment, String type) {
        this.id = UUID.randomUUID().toString();
        this.comment = comment;
        this.type = type;
    }

    public String id;
    public String comment;
    public String type;
}
