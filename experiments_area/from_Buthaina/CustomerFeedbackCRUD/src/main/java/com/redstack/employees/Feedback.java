package com.redstack.employees;
import com.redstack.employees.enums.FeedbackType;

public class Feedback {

    private String id;
    private String message;
    private String customerId;
    private FeedbackType type;

    // Empty constructor
    public Feedback() {
    }

    // Previous constructor
    public Feedback(String id, String message, String customerId) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
    }

    // New constructor with feedback type
    public Feedback(String id, String message,
                    String customerId, FeedbackType type) {
        this.id = id;
        this.message = message;
        this.customerId = customerId;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }
}