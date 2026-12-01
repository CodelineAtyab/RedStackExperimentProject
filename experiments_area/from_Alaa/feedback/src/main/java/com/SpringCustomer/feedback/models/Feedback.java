package com.SpringCustomer.feedback.models;
import com.SpringCustomer.feedback.enums.FeedbackType;

public class Feedback {

    private String id;
    private String name;
    private String message;
    private FeedbackType type;
    private String customerId;

    // Default constructor
    public Feedback() {
    }

    public Feedback(String id, String name, String message) {
        this.id = id;
        this.name = name;
        this.message = message;
    }

    // New constructor for #710
    public Feedback(String id, String name, String message,
                    FeedbackType type, String customerId) {
        this.id = id;
        this.name = name;
        this.message = message;
        this.type = type;
        this.customerId = customerId;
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
    public FeedbackType getType(){return type;}
    public String getCustomerId(){return customerId;}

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
    public void setType(FeedbackType type){this.type=type;}
    public void setCustomerId(String customerId){this.customerId=customerId;}
}