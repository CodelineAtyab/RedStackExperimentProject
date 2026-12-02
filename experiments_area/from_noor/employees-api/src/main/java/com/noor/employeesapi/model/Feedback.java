package com.noor.employeesapi.model;
import com.noor.employeesapi.enums.FeedbackType;

public class Feedback {

    private String id;
    private String customerId;
    private String message;
    private int rating;
    private FeedbackType type;

    public Feedback() {
    }

    public Feedback(String id, String customerId, String message, int rating , FeedbackType type) {
        this.id = id;
        this.customerId = customerId;
        this.message = message;
        this.rating = rating;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getRating() {
        return rating;
    }

    public void setRating(int rating) {
        this.rating = rating;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }
}

