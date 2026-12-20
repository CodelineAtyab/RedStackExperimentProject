package com.redstack.feedbackcrudcustomerlink.controller;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.redstack.feedbackcrudcustomerlink.dto.FeedbackRequest;
import com.redstack.feedbackcrudcustomerlink.dto.FeedbackResponse;
import com.redstack.feedbackcrudcustomerlink.model.Feedback;
import com.redstack.feedbackcrudcustomerlink.model.FeedbackType;
import com.redstack.feedbackcrudcustomerlink.service.FeedbackService;

@RestController
public class FeedbackController {

    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping("/feedback")
    public ResponseEntity<List<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping("/feedbacks/type/{type}")
    public ResponseEntity<?> getFeedbackByType(@PathVariable String type) {
        FeedbackType feedbackType;
        try {
            feedbackType = FeedbackType.valueOf(type.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            log.warn("Rejected unknown feedback type: {}", type);
            return ResponseEntity.badRequest().body("Unknown feedback type: " + type + ". Use PRAISE, COMPLAIN or SUGGESTION");
        }
        List<Feedback> feedbackList = feedbackService.getFeedbackByType(feedbackType);
        if (feedbackList.isEmpty()) {
            log.warn("No feedback found with type: {}", feedbackType);
        } else {
            log.info("Retrieved {} feedback records of type {}", feedbackList.size(), feedbackType);
        }
        return ResponseEntity.ok(feedbackList);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping("/feedbacks/customer")
    public ResponseEntity<?> getFeedbackByCustomerName(@RequestParam(required = false) String name) {
        if (name == null || name.isBlank()) {
            log.warn("Feedback lookup rejected: query parameter 'name' is missing or blank");
            return ResponseEntity.badRequest().body("Query parameter 'name' is required, e.g. /feedbacks/customer?name=Salma");
        }
        List<Feedback> feedbackList = feedbackService.getFeedbackByCustomerName(name);
        if (feedbackList.isEmpty()) {
            log.warn("No feedback found for customer name: {}", name);
        } else {
            log.info("Retrieved {} feedback records for customer {}", feedbackList.size(), name);
        }
        return ResponseEntity.ok(feedbackList);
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
    public ResponseEntity<?> createFeedback(@RequestBody FeedbackRequest request) {
        if (request.getType() == null) {
            return ResponseEntity.badRequest().body("Feedback type is required: PRAISE, COMPLAIN or SUGGESTION");
        }
        Feedback feedback = new Feedback();
        feedback.message = request.getMessage();
        feedback.type = request.getType();
        Feedback created = feedbackService.createFeedback(feedback, request.getCustomerId());
        if (created == null) {
            return ResponseEntity.badRequest().body("Customer does not exist: customerId=" + request.getCustomerId());
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created, "Feedback created"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/feedback/{id}")
    public ResponseEntity<?> updateFeedback(@PathVariable String id, @RequestBody FeedbackRequest request) {
        if (feedbackService.getFeedbackById(id).isEmpty()) {
            return feedbackNotFound(id);
        }
        if (request.getType() == null) {
            return ResponseEntity.badRequest().body("Feedback type is required: PRAISE, COMPLAIN or SUGGESTION");
        }
        Feedback feedback = new Feedback();
        feedback.message = request.getMessage();
        feedback.type = request.getType();
        Optional<Feedback> updated = feedbackService.updateFeedback(id, feedback, request.getCustomerId());
        if (updated.isEmpty()) {
            return ResponseEntity.badRequest().body("Customer does not exist: customerId=" + request.getCustomerId());
        }
        return ResponseEntity.ok(toResponse(updated.get(), "Feedback updated"));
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
        List<Feedback> feedbackList = feedbackService.getFeedbackByCustomerId(id);
        if (feedbackList == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found: id=" + id);
        }
        return ResponseEntity.ok(feedbackList);
    }

    private FeedbackResponse toResponse(Feedback feedback, String messageType) {
        String customerId = feedback.customer == null ? null : feedback.customer.id;
        return new FeedbackResponse(feedback.id, feedback.message, customerId, feedback.type, messageType);
    }

    private ResponseEntity<String> feedbackNotFound(String id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback not found: id=" + id);
    }
}
