package com.redstack.EmployeesApi.controller;

import com.redstack.EmployeesApi.enums.FeedbackType;
import com.redstack.EmployeesApi.dto.FeedbackRequest;
import com.redstack.EmployeesApi.dto.FeedbackResponse;
import com.redstack.EmployeesApi.model.Feedback;
import com.redstack.EmployeesApi.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import com.redstack.EmployeesApi.dto.FeedbackUpdateRequest;
import com.redstack.EmployeesApi.enums.FeedbackType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {
    @Autowired
    private FeedbackService feedbackService;
    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedbackById(@PathVariable String id) {
        Optional<Feedback> feedback = feedbackService.getFeedbackById(id);

        if (feedback.isEmpty()) {
            return feedbackNotFound(id);
        }

        Feedback found = feedback.get();
        FeedbackResponse response = new FeedbackResponse(found.getId(), found.getMessage(), found.getCustomerId(), found.getType()).setStatusMessage("Feedback exists", "INFO");

        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<?> createFeedback(@RequestHeader(value = "X-Customer-Id", required = false) String customerId, @RequestBody FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            return badRequest("X-Customer-Id header is required");
        }

        if (request == null || request.message == null || request.message.isBlank()) {
            return badRequest("Feedback message is required");
        }

        if (request.type == null) {
            return badRequest("Choose a feedback type: PRAISE, COMPLAIN, or SUGGESTION");
        }

        Feedback feedback = new Feedback(request.message, null, request.type);
        Optional<Feedback> created = feedbackService.createFeedback(customerId, feedback);

        if (created.isEmpty()) {
            return badRequest("Customer " + customerId + " does not exist");
        }

        Feedback saved = created.get();
        FeedbackResponse response = new FeedbackResponse(saved.getId(), saved.getMessage(), saved.getCustomerId(), saved.getType()).setStatusMessage("Feedback created", "INFO");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackUpdateRequest replacement) {

        if (replacement == null || replacement.message == null || replacement.message.isBlank()) {
            return badRequest("Feedback message is required");
        }

        if (replacement.customerId == null || replacement.customerId.isBlank()) {
            return badRequest("Customer ID is required");
        }

        if (replacement.type == null) {
            return badRequest("Choose a feedback type: PRAISE, COMPLAIN, or SUGGESTION");
        }

        if (feedbackService.getFeedbackById(id).isEmpty()) {
            return feedbackNotFound(id);
        }

        Feedback changes = new Feedback(replacement.message, null, replacement.type);
        Optional<Feedback> updated =
                feedbackService.updateFeedback(id, changes, replacement.customerId);

        if (updated.isEmpty()) {
            return badRequest("Customer " + replacement.customerId + " does not exist");
        }

        Feedback saved = updated.get();
        FeedbackResponse response = new FeedbackResponse(
                saved.getId(),
                saved.getMessage(),
                saved.getCustomerId(),
                saved.getType()
        ).setStatusMessage("Feedback updated", "INFO");

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {
        Optional<Feedback> deleted = feedbackService.deleteFeedback(id);

        if (deleted.isEmpty()) {
            return feedbackNotFound(id);
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(Map.of("message", "Feedback " + id + " deleted"));
    }

    private ResponseEntity<Map<String, String>> feedbackNotFound(String id) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message", "Feedback " + id + " not found"));
    }

    private ResponseEntity<Map<String, String>> badRequest(String message) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("message", message));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, String>> handleInvalidJson(HttpMessageNotReadableException exception) {
        return badRequest("Could not read the request. Check the JSON format and feedback type (PRAISE, COMPLAIN, SUGGESTION).");
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Feedback>> getFeedbackByType(@PathVariable FeedbackType type) {
        List<Feedback> results = feedbackService.getFeedbackByType(type);

        if (results.isEmpty()) {
            log.warn("No feedback found for type {}", type);
        } else {
            log.info("Found {} feedbacks of type {}", results.size(), type);
        }

        return ResponseEntity.ok(results);
    }

    @GetMapping("/customer")
    public ResponseEntity<List<Feedback>> getFeedbackByCustomerName(@RequestParam String name) {
        List<Feedback> results = feedbackService.getFeedbackByCustomerName(name);

        if (results.isEmpty()) {
            log.warn("No feedback found for customer name {}", name);
        } else {
            log.info("Found {} feedbacks for customer name {}", results.size(), name);
        }

        return ResponseEntity.ok(results);
    }
}