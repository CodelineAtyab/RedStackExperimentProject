package com.example.PractisingReadingRequest.exception;

import com.example.PractisingReadingRequest.enums.FeedbackType;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Arrays;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleBadBody(HttpMessageNotReadableException ex) {
        String message = "request body is invalid. If you send a type, it must be one of "
                + Arrays.toString(FeedbackType.values());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", message));
    }

    // #930: show the Gmail API error (e.g. 403 = missing gmail.readonly scope) instead of a 500
    @ExceptionHandler(GmailApiException.class)
    public ResponseEntity<Map<String, String>> handleGmail(GmailApiException ex) {
        return ResponseEntity.status(ex.getStatus()).body(Map.of("message", ex.getMessage()));
    }
}