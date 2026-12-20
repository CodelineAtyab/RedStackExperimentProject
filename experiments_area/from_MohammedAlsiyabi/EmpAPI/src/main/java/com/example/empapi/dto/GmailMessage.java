package com.example.empapi.dto;

public class GmailMessage {
    public String from;
    public String subject;
    public String snippet;

    public GmailMessage(String from, String subject, String snippet) {
        this.from = from;
        this.subject = subject;
        this.snippet = snippet;
    }
}
