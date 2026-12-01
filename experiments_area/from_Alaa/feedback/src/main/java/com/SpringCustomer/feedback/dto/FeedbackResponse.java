package com.SpringCustomer.feedback.dto;

public class FeedbackResponse {

    private String id;
    private String name;
    private String message;
    private String statusMessage;

    public FeedbackResponse(String id, String name, String message, String statusMessage) {
        this.id = id;
        this.name = name;
        this.message = message;
        this.statusMessage = statusMessage;
    }

    // Setters with object chaining
    public FeedbackResponse setId(String id) {
        this.id = id;
        return this;
    }

    public FeedbackResponse setName(String name) {
        this.name = name;
        return this;
    }

    public FeedbackResponse setMessage(String message) {
        this.message = message;
        return this;
    }

    public FeedbackResponse setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
        return this;
    }

    // Getters
    public String getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getMessage() {
        return this.message;
    }

    public String getStatusMessage() {
        return this.statusMessage;
    }
}