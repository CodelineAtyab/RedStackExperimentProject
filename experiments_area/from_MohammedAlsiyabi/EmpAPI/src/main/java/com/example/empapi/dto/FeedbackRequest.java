package com.example.empapi.dto;


public class FeedbackRequest {
    public String text;
    public Integer rating; // Integer (not int) so a missing rating is null and we can answer 400

    public FeedbackRequest() {
    }

    public FeedbackRequest(String text, Integer rating) {
        this.text = text;
        this.rating = rating;
    }
}