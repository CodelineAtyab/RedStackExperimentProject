package com.redstack.EmployeesApi.controller;

import com.redstack.EmployeesApi.dto.FeedbackRequest;
import com.redstack.EmployeesApi.dto.FeedbackResponse;
import com.redstack.EmployeesApi.model.Feedback;
import com.redstack.EmployeesApi.service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {
    @Autowired
    private FeedbackService feedbackService;

    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable String id) {
        Optional<Feedback> feedback = feedbackService.getFeedbackById(id);

        if (feedback.isEmpty()) {
            FeedbackResponse response = new FeedbackResponse(id, null, null).setStatusMessage("Feedback " + id + " not found", "ERROR");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Feedback foundFeedback = feedback.get();

        FeedbackResponse response = new FeedbackResponse(foundFeedback.id, foundFeedback.message, foundFeedback.customerId).setStatusMessage("Feedback exists", "INFO");
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<?> createFeedback(@RequestBody FeedbackRequest request) {
        Feedback feedback = new Feedback(null, request.message, request.customerId);
        Optional<Feedback> created = feedbackService.createFeedback(feedback);

        if (created.isEmpty()) {
            FeedbackResponse response = new FeedbackResponse(null, request.message, request.customerId).setStatusMessage("Customer " + request.customerId + " does not exist", "ERROR");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Feedback createdFeedback = created.get();

        FeedbackResponse response = new FeedbackResponse(createdFeedback.id, createdFeedback.message, createdFeedback.customerId).setStatusMessage("Feedback created", "INFO");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id, @RequestBody Feedback replacement) {

        Optional<Feedback> updated = feedbackService.updateFeedback(id, replacement);

        if (updated.isPresent()) {
            return ResponseEntity.ok(updated.get());
        }

        if (feedbackService.getFeedbackById(id).isEmpty()) {
            return feedbackNotFound(id);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Customer " + replacement.customerId + " does not exist"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {
        Optional<Feedback> deleted = feedbackService.deleteFeedback(id);

        if (deleted.isEmpty()) {
            return feedbackNotFound(id);
        }

        return ResponseEntity.ok(Map.of("message", "Feedback " + id + " deleted"));
    }

    private ResponseEntity<Map<String, String>> feedbackNotFound(String id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Feedback " + id + " not found"));
    }
}
