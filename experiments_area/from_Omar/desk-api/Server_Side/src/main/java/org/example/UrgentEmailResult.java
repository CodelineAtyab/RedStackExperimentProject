package org.example;

public class UrgentEmailResult {

    private String from;
    private String subject;
    private boolean urgent;
    private String matched;

    public UrgentEmailResult(String from, String subject, boolean urgent, String matched) {
        this.from = from;
        this.subject = subject;
        this.urgent = urgent;
        this.matched = matched;
    }

    public String getFrom() {
        return from;
    }

    public String getSubject() {
        return subject;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public String getMatched() {
        return matched;
    }
}


