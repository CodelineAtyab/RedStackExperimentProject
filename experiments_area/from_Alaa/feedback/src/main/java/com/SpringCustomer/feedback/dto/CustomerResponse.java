package com.SpringCustomer.feedback.dto;

public class CustomerResponse {

    private String id;
    private String name;
    private String message;

    // Constructor
    public CustomerResponse(String id, String name, String message) {
        this.id = id;
        this.name = name;
        this.message = message;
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

    // Setters with object chaining
    public CustomerResponse setId(String id) {
        this.id = id;
        return this;
    }

    public CustomerResponse setName(String name) {
        this.name = name;
        return this;
    }

    public CustomerResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}