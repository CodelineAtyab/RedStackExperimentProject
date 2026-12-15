package com.redstack.objectchainingpart2.dto;

public class CustomerResponse {

    private String id;
    private String name;
    private String message;

    public CustomerResponse() {
    }

    public CustomerResponse(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public CustomerResponse setName(String name) {
        this.name = name;
        return this;
    }

    public String getMessage() {
        return message;
    }

    public CustomerResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}