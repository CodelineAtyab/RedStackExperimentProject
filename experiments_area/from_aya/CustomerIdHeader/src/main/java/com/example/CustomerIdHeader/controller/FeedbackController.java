package com.example.CustomerIdHeader.controller;

import com.example.CustomerIdHeader.dto.FeedbackRequest;
import com.example.CustomerIdHeader.service.FeedbackService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping
    public ResponseEntity<?> getAllFeedback() {
        return feedbackService.getAllFeedback();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable String id) {
        return feedbackService.getFeedback(id);
    }

    @PostMapping
    public ResponseEntity<?> addFeedback(
            @RequestHeader("X-Customer-Id") String customerId,
            @RequestBody FeedbackRequest request) {

        if (customerId.isBlank()) {
            return feedbackService.badFeedback(
                    request, "X-Customer-Id header is required");
        }

        return feedbackService.addFeedback(customerId, request);
    }
}