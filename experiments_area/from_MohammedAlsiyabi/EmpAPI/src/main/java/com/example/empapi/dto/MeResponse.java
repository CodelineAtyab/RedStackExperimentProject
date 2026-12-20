package com.example.empapi.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MeResponse {
    public String name;
    public String email;
    public String message;

    public MeResponse(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public MeResponse setMessage(String message) {
        this.message = message;
        return this;
    }
}
