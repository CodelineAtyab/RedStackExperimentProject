package com.example.EnumRefactorSpring.Security.controller;

import com.example.EnumRefactorSpring.Security.dto.FeedbackRequest;
import com.example.EnumRefactorSpring.Security.dto.FeedbackResponse;
import com.example.EnumRefactorSpring.Security.model.Feedback;
import com.example.EnumRefactorSpring.Security.service.CustomerService;
import com.example.EnumRefactorSpring.Security.service.FeedbackService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerService customerService;

    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.badRequest().body(
                    new FeedbackResponse(null, null, customerId,
                            null, "X-Customer-Id header is required"));
        }

        if (request == null || request.getComment() == null ||
                request.getComment().isBlank()) {
            return ResponseEntity.badRequest().body(
                    new FeedbackResponse(null, null, customerId,
                            null, "comment is required"));
        }

        if (request.getType() == null) {
            return ResponseEntity.badRequest().body(
                    new FeedbackResponse(null, request.getComment(),
                            customerId, null, "type is required"));
        }

        if (customerService.getCustomerById(customerId) == null) {
            return ResponseEntity.badRequest().body(
                    new FeedbackResponse(null, request.getComment(),
                            customerId, request.getType(),
                            "customer " + customerId + " does not exist"));
        }

        Feedback feedback = new Feedback(
                null,
                request.getComment(),
                customerId,
                request.getType()
        );

        Feedback newFeedback = feedbackService.addFeedback(feedback);

        FeedbackResponse response = new FeedbackResponse(
                newFeedback.getId(),
                newFeedback.getMessage(),
                newFeedback.getCustomerId(),
                newFeedback.getType(),
                "Created"
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<Feedback> feedbacks = feedbackService.getAllFeedback();
        List<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbacks) {
            responses.add(new FeedbackResponse(
                    feedback.getId(),
                    feedback.getMessage(),
                    feedback.getCustomerId(),
                    feedback.getType(),
                    "Success"
            ));
        }

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {
            return ResponseEntity.notFound().build();
        }

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId(),
                feedback.getType(),
                "Success"
        );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackRequest request) {

        Feedback existingFeedback = feedbackService.getFeedbackById(id);

        if (existingFeedback == null) {
            return ResponseEntity.notFound().build();
        }

        if (request == null || request.getComment() == null ||
                request.getComment().isBlank()) {
            return ResponseEntity.badRequest().body(
                    new FeedbackResponse(id, null,
                            existingFeedback.getCustomerId(),
                            null, "comment is required"));
        }

        if (request.getType() == null) {
            return ResponseEntity.badRequest().body(
                    new FeedbackResponse(id, request.getComment(),
                            existingFeedback.getCustomerId(),
                            null, "type is required"));
        }

        Feedback feedback = new Feedback(
                id,
                request.getComment(),
                existingFeedback.getCustomerId(),
                request.getType()
        );

        Feedback updatedFeedback = feedbackService.updateFeedback(id, feedback);

        FeedbackResponse response = new FeedbackResponse(
                updatedFeedback.getId(),
                updatedFeedback.getMessage(),
                updatedFeedback.getCustomerId(),
                updatedFeedback.getType(),
                "Updated"
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable String id) {
        boolean deleted = feedbackService.deleteFeedback(id);

        if (!deleted) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}
