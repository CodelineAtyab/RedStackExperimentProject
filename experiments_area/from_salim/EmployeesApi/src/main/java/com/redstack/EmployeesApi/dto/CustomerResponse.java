package com.redstack.EmployeesApi.dto;

public class CustomerResponse {
    public String id;
    public String name;
    public String message;
    public String messageType;

    public CustomerResponse() {
    }

    public CustomerResponse(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public CustomerResponse setMessage(String message, String messageType) {
        this.message = message;
        this.messageType = messageType;
        return this;
    }
}
