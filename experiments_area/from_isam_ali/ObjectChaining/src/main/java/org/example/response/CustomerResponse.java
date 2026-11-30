package org.example.response;

public class CustomerResponse {

    public String id;
    public String name;
    public String message;

    public CustomerResponse(String id, String name) {
        this.id = id;
        this.name = name;
    }

    // chained method (Part 1, #681): returns this so calls can be linked
    public CustomerResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}