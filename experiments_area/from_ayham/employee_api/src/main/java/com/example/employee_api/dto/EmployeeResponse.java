package com.example.employee_api.dto;

public class EmployeeResponse {
    public String name;
    public String message;
    public String id;

    public EmployeeResponse() {
    }

    public EmployeeResponse(String name, String id) {
        this.name = name;
        this.id = id;
    }

    public EmployeeResponse setMessage(String message) {
        this.message = message;
        return this;
    }
    
}
