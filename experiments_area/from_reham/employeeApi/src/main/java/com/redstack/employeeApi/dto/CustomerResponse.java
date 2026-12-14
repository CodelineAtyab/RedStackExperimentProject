package com.redstack.employeeApi.dto;

public class CustomerResponse {
    private String id;
    private String name;
    private String message;

    public CustomerResponse(String id, String name, String message) {
        this.id = id;
        this.name = name;
        this.message = message;
    }

    public String getId() {return id;}
    public String getName() {return name;}
    public String getMessage() {return message;}

    public CustomerResponse setId(String id) {
        this.id = id;
        return this;
    }
    public CustomerResponse setName(String name) {
        this.name = name;
        return this;}
    public CustomerResponse setMessage(String message) {
        this.message = message;
        return this;
    }


}
