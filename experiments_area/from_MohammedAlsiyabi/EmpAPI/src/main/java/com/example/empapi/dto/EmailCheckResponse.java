package com.example.empapi.dto;

public class EmailCheckResponse {
    public String from;
    public String subject;
    public boolean urgent;
    public String matched;

    public EmailCheckResponse(String from, String subject, boolean urgent, String matched) {
        this.from = from;
        this.subject = subject;
        this.urgent = urgent;
        this.matched = matched;
    }
}
