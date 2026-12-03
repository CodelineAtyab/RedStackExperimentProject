package com.noor.employeesapi.dto;
import com.noor.employeesapi.enums.FeedbackType;

public class FeedbackCreateRequest {

    private String message;
    private Integer rating;
    private FeedbackType type;

    public FeedbackCreateRequest() {
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Integer getRating() {
        return rating;
    }

    public void setRating(Integer rating) {
        this.rating = rating;
    }

    public FeedbackType getType() {
        return type;
    }

    public void setType(FeedbackType type) {
        this.type = type;
    }
}