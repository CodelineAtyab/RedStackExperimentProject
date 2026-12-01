package com.SpringCustomer.feedback.dto;

public class CustomerRequest {

    private String name;

    // Parameterized constructor
    public CustomerRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }
}