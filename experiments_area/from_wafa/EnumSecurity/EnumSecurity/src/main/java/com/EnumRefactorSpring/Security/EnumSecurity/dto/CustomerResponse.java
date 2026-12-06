package com.EnumRefactorSpring.Security.EnumSecurity.dto;

public class CustomerResponse {

    public String customerId;
    public String name;
    public String message;

    public CustomerResponse(String name) {
        this.name = name;
    }

    public CustomerResponse setCustomerId(String customerId) {
        this.customerId = customerId;
        return this;
    }

    public CustomerResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}