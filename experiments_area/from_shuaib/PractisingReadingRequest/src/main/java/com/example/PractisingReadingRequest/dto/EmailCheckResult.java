package com.example.PractisingReadingRequest.dto;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

// #930: one entry in the JSON list returned by GET /gmail/urgent
@JsonPropertyOrder({"from", "subject", "urgent", "matched"})
public class EmailCheckResult {
    public String from;
    public String subject;
    public boolean urgent;
    public String matched; // the word/phrase the regex found, or null

    public EmailCheckResult(String from, String subject, String matched) {
        this.from = from;
        this.subject = subject;
        this.matched = matched;
        this.urgent = matched != null;
    }
}
