package com.noor.employeesapi.dto;

public class CustomerResponse {

    private String id;
    private String name;
    private String email;

    public CustomerResponse() {
    }

    public CustomerResponse setId(String id) {
        this.id = id;
        return this;
    }

    public CustomerResponse setName(String name) {
        this.name = name;
        return this;
    }

    public CustomerResponse setEmail(String email) {
        this.email = email;
        return this;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}