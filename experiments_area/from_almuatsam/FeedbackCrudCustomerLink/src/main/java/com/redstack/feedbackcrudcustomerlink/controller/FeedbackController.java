package com.redstack.feedbackcrudcustomerlink.controller;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.redstack.feedbackcrudcustomerlink.dto.FeedbackRequest;
import com.redstack.feedbackcrudcustomerlink.dto.FeedbackResponse;
import com.redstack.feedbackcrudcustomerlink.model.Feedback;
import com.redstack.feedbackcrudcustomerlink.service.FeedbackService;

@RestController
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping("/feedback")
    public ResponseEntity<List<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping("/feedback/{id}")
    public ResponseEntity<?> getSpecificFeedback(@PathVariable String id) {
        Optional<Feedback> feedback = feedbackService.getFeedbackById(id);
        if (feedback.isPresent()) {
            return ResponseEntity.ok(feedback.get());
        }
        return feedbackNotFound(id);
    }

    @PostMapping("/feedback")
    public ResponseEntity<FeedbackResponse> createFeedback(@RequestBody FeedbackRequest request) {
        Feedback feedback = new Feedback();
        feedback.id = UUID.randomUUID().toString();
        feedback.message = request.getMessage();
        feedback.customerId = request.getCustomerId();
        feedback.type = request.getType();
        Feedback created = feedbackService.createFeedback(feedback);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created, "Feedback created"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/feedback/{id}")
    public ResponseEntity<?> updateFeedback(@PathVariable String id, @RequestBody FeedbackRequest request) {
        Feedback feedback = new Feedback();
        feedback.message = request.getMessage();
        feedback.customerId = request.getCustomerId();
        feedback.type = request.getType();
        Optional<Feedback> updated = feedbackService.updateFeedback(id, feedback);
        if (updated.isPresent()) {
            return ResponseEntity.ok(toResponse(updated.get(), "Feedback updated"));
        }
        return feedbackNotFound(id);
    }

    @DeleteMapping("/feedback/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        if (feedbackService.deleteFeedback(id)) {
            return ResponseEntity.ok("Feedback deleted: id=" + id);
        }
        return feedbackNotFound(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/feedback")
    public ResponseEntity<String> deleteAllFeedback() {
        feedbackService.deleteAllFeedback();
        return ResponseEntity.ok("All feedback deleted");
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping("/customers/{id}/feedback")
    public ResponseEntity<?> getFeedbackByCustomer(@PathVariable String id) {
        return ResponseEntity.ok(feedbackService.getFeedbackByCustomerId(id));
    }

    private FeedbackResponse toResponse(Feedback feedback, String messageType) {
        return new FeedbackResponse(feedback.id, feedback.message, feedback.customerId, feedback.type,
                messageType);
    }

    private ResponseEntity<String> feedbackNotFound(String id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback not found: id=" + id);
    }
}
