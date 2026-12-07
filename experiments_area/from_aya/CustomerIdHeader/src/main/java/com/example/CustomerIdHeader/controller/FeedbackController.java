package com.example.CustomerIdHeader.controller;

import com.example.CustomerIdHeader.dto.FeedbackRequest;
import com.example.CustomerIdHeader.dto.FeedbackResponse;
import com.example.CustomerIdHeader.model.Feedback;
import com.example.CustomerIdHeader.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Feedback> getFeedback(@PathVariable String id) {

        Feedback feedback = feedbackService.getFeedback(id);

        if (feedback == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(feedback);
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false") //x-customer-id-->send customer id in the header not insaid json 
                                                                      //if we remove it the application will not know who send the feedback 
            String customerId,
            @RequestBody FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(
                            null, null, null, null,
                            "X-Customer-Id header is required"));
        }

        if (request == null || request.getMessage() == null
                || request.getMessage().isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(
                            null, null, customerId, null,
                            "comment is required"));
        }

        if (request.getType() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(
                            null, null, customerId, null,
                            "type is required"));
        }

        FeedbackResponse feedback =
                feedbackService.addFeedback(customerId, request);

        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(
                            null, null, customerId, null,
                            "customer " + customerId + " does not exist"));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(feedback);
    }
}
