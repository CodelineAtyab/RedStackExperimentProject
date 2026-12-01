package org.example;

public class CustomerResponse {
    public String id;
    public String name;
    public String message;

    public CustomerResponse() {
    }

    public CustomerResponse(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public CustomerResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}