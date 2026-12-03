package com.RedStack.DeskAPIs.model;

public class Feedback {
    public String id;
    public String customerId;
    public String comment;

    public Feedback(String id, String name, String comment) {
        this.id = id;
        this.customerId = name;
        this.comment = comment;
    }
}
