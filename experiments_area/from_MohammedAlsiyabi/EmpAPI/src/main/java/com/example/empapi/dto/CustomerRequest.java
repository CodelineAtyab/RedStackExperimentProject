package com.example.empapi.dto;

/** Incoming JSON for POST /customers. Only "name" can be sent. */
public class CustomerRequest {
    public String name;

    public CustomerRequest() {
    }

    public CustomerRequest(String name) {
        this.name = name;
    }
}
