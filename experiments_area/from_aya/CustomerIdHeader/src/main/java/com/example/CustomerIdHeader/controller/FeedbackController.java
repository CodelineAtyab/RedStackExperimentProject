package com.example.CustomerIdHeader.controller;

import com.example.CustomerIdHeader.dto.FeedbackRequest;
import com.example.CustomerIdHeader.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping
    public ResponseEntity<Object> getAllFeedback() {
        return feedbackService.getAllFeedback();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Object> getFeedback(@PathVariable String id) {
        return feedbackService.getFeedback(id);
    }

    @PostMapping
    public ResponseEntity<Object> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false)
            String customerId,
            @RequestBody FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("X-Customer-Id header is required");
        }

        if (request == null || request.getMessage() == null
                || request.getMessage().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Comment is required");
        }

        if (request.getType() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Feedback type is required");
        }

        return feedbackService.addFeedback(customerId, request);
    }
}
