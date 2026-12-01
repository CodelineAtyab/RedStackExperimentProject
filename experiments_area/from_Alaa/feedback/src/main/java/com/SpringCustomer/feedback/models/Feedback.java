package com.SpringCustomer.feedback.models;

public class Feedback {

    private String id;
    private String name;
    private String message;

    // Default constructor
    public Feedback() {
    }

    // Parameterized constructor
    public Feedback(String id, String name, String message) {
        this.id = id;
        this.name = name;
        this.message = message;
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getMessage() {
        return message;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}