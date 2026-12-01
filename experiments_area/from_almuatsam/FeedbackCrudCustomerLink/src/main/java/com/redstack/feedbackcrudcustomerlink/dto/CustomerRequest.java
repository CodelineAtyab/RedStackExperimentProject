package com.redstack.feedbackcrudcustomerlink.dto;

public class CustomerRequest {
    private String name;

    public CustomerRequest() {
    }

    public CustomerRequest(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
