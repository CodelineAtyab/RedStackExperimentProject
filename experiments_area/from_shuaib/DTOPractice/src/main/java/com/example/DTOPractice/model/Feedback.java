package com.example.DTOPractice.model;

public class Feedback {
    private String id;
    private String customerId;
    private String text;

    public Feedback(String id, String customerId, String text) {
        this.id = id;
        this.customerId = customerId;
        this.text = text;
    }

    public String getId() { return id; }
    public String getCustomerId() { return customerId; }
    public String getText() { return text; }
}