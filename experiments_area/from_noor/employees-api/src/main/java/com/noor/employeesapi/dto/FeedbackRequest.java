package com.noor.employeesapi.dto;
import com.noor.employeesapi.enums.FeedbackType;

public class FeedbackRequest {

    private String customerId;
    private String message;
    private int rating;
    private FeedbackType type;

    public FeedbackRequest() {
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