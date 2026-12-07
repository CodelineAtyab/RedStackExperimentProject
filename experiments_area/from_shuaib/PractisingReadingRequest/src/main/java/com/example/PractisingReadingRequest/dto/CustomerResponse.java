package com.example.PractisingReadingRequest.dto;

public class CustomerResponse {
    public String id;
    public String name;
    public String message;

    public CustomerResponse(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public CustomerResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}