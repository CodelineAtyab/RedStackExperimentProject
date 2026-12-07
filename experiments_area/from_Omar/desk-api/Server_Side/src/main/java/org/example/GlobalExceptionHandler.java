package org.example;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.NoSuchElementException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<FeedbackResponse> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new FeedbackResponse(null, null, null)
                        .setStatusMessage("Invalid request body or feedback type (allowed: PRAISE, COMPLAIN, SUGGESTION)"));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<FeedbackResponse> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new FeedbackResponse(null, null, null)
                        .setStatusMessage(ex.getMessage()));
    }
}