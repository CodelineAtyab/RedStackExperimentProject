package com.example.PractisingReadingRequest.exception;

// #930: thrown when the Gmail API does not answer 200
public class GmailApiException extends RuntimeException {
    private final int status;

    public GmailApiException(int status, String message) {
        super(message);
        this.status = status;
    }

    public int getStatus() {
        return status;
    }
}
