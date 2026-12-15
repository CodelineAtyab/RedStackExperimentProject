package com.abdullah.employees.dto;

public class CustomerResponse {
    public final String id;
    public final String name;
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
