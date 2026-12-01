package com.redstack.employeeApi.Controllers;


import com.redstack.employeeApi.Feedback;
import com.redstack.employeeApi.services.FeedbackService;
import com.redstack.employeeApi.dto.FeedbackRequest;
import com.redstack.employeeApi.dto.FeedbackResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;

import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    //GET ALL FEEDBACK
    @GetMapping
    public ResponseEntity<?> getFeedbacks() {
        List<Feedback> feedbacks = feedbackService.getFeedbacks();
        List<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbacks) {
            FeedbackResponse response = new FeedbackResponse(
                    feedback.getId(),
                    feedback.getMessage(),
                    feedback.getCustomerId(),
                    "Feedback found"
            );

            responses.add(response);
        }

        return ResponseEntity.ok(responses);
    }

    //GET ONE FEEDBACK
    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedbackById(@PathVariable String id) {
        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {
            FeedbackResponse response = new FeedbackResponse(
                    id, null, null, "Feedback not found"
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId(),
                "Feedback found"
        );

        return ResponseEntity.ok(response);
    }

    //POST - Add feedback
    @PostMapping
    public ResponseEntity<?> addFeedback(@RequestBody FeedbackRequest request) {
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().body("Feedback message is required");
        }
        if (request.getCustomerId() == null || request.getCustomerId().isBlank()) {
            return ResponseEntity.badRequest().body("Customer ID is required");
        }

        Feedback feedback = new Feedback(
                null,
                request.getMessage(),
                request.getCustomerId()
        );

        boolean added = feedbackService.addFeedback(feedback);

        if (!added) {
            FeedbackResponse response = new FeedbackResponse(
                    null,
                    request.getMessage(),
                    request.getCustomerId(),
                    "Customer not found"
            );
            return ResponseEntity.badRequest().body(response);
        }

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId(),
                "Feedback created successfully"
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    //PUT - Update feedback
    // PUT - Update feedback
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackRequest request) {

        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().body("Feedback message is required");
        }

        if (request.getCustomerId() == null || request.getCustomerId().isBlank()) {
            return ResponseEntity.badRequest().body("Customer ID is required");
        }

        Feedback existingFeedback = feedbackService.getFeedbackById(id);

        if (existingFeedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback not found");
        }

        Feedback updatedFeedback = new Feedback(
                null,
                request.getMessage(),
                request.getCustomerId()
        );

        boolean updated = feedbackService.updateFeedback(id, updatedFeedback);

        if (!updated) {
            return ResponseEntity.badRequest().body("Customer not found");
        }

        Feedback feedback = feedbackService.getFeedbackById(id);

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId(),
                "Feedback updated successfully"
        );

        return ResponseEntity.ok(response);
    }
    //DELETE a feedback BY ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {
        boolean deleted = feedbackService.deleteFeedback(id);

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback with id " + id + " not found");
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback deleted");
    }

}