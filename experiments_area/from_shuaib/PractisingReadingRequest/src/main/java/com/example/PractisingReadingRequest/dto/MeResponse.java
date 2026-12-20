package com.example.PractisingReadingRequest.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

// #930: what GET /me returns for a user who signed in with Google
@JsonPropertyOrder({"name", "email"})
public class MeResponse {
    public String name;
    public String email;

    public MeResponse(String name, String email) {
        this.name = name;
        this.email = email;
    }
}
