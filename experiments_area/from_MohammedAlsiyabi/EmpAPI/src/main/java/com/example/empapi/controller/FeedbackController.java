package com.example.empapi.controller;

import com.example.empapi.dto.FeedbackRequest;
import com.example.empapi.dto.FeedbackResponse;
import com.example.empapi.enums.FeedbackType;
import com.example.empapi.model.Customer;
import com.example.empapi.model.Feedback;
import com.example.empapi.service.CustomerService;
import com.example.empapi.service.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {
    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    private final FeedbackService feedbackService;
    private final CustomerService customerService;

    public FeedbackController(FeedbackService feedbackService, CustomerService customerService) {
        this.feedbackService = feedbackService;
        this.customerService = customerService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<FeedbackResponse> responses = feedbackService.findAll().stream()
                .map((feedback) -> new FeedbackResponse(
                        feedback.getId(), feedback.getCustomer().getId(), feedback.getText(),
                        feedback.getRating(), feedback.getType()))
                .toList();
        log.info("GET /feedback - returned {} feedback records", responses.size());
        return ResponseEntity.ok(responses);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping("/type/{type}")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByType(@PathVariable FeedbackType type) {
        List<FeedbackResponse> responses = feedbackService.findByType(type).stream()
                .map(feedback -> new FeedbackResponse(feedback.getId(), feedback.getCustomerId(),
                        feedback.getText(), feedback.getRating(), feedback.getType()))
                .toList();
        if (responses.isEmpty()) {
            log.warn("GET /feedback/type/{} - no feedback found", type);
        } else {
            log.info("GET /feedback/type/{} - found {} feedback records", type, responses.size());
        }
        return ResponseEntity.ok(responses);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping("/customer")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByCustomer(@RequestParam String name) {
        List<FeedbackResponse> responses = feedbackService.findByCustomerName(name).stream()
                .map(feedback -> new FeedbackResponse(feedback.getId(), feedback.getCustomerId(),
                        feedback.getText(), feedback.getRating(), feedback.getType()))
                .toList();
        if (responses.isEmpty()) {
            log.warn("GET /feedback/customer - no feedback found for customer name '{}'", name);
        } else {
            log.info("GET /feedback/customer - found {} feedback records for customer name '{}'", responses.size(), name);
        }
        return ResponseEntity.ok(responses);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(@PathVariable String id) {
        Feedback feedback = feedbackService.findById(id);
        if (feedback == null) {
            log.warn("GET /feedback/{} - feedback not found", id);
            FeedbackResponse notFound = new FeedbackResponse(id, null, null, 0, null)
                    .setMessage("Feedback " + id + " not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }
        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(), feedback.getCustomer().getId(), feedback.getText(),
                feedback.getRating(), feedback.getType())
                .setMessage("Feedback exists");
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody FeedbackRequest request) {
        if (customerId == null || customerId.isBlank()) {
            FeedbackResponse badRequest = new FeedbackResponse(null, null, null, 0, null)
                    .setMessage("X-Customer-Id header is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }
        if (request.text == null || request.text.isBlank()) {
            FeedbackResponse badRequest = new FeedbackResponse(null, null, null, 0, null)
                    .setMessage("text is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }
        if (request.rating == null) {
            FeedbackResponse badRequest = new FeedbackResponse(null, null, null, 0, null)
                    .setMessage("rating is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }
        if (request.type == null) {
            FeedbackResponse badRequest = new FeedbackResponse(null, null, null, 0, null)
                    .setMessage("type is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }

        Customer customer = customerService.findById(customerId);
        if (customer == null) {
            log.warn("POST /feedback - rejected, customer {} does not exist", customerId);
            FeedbackResponse badRequest = new FeedbackResponse(null, null, null, 0, null)
                    .setMessage("customer " + customerId + " does not exist");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }

        Feedback feedback = new Feedback(customer, request.text, request.rating, request.type);
        Feedback saved = feedbackService.create(feedback);
        log.info("POST /feedback - created feedback {} for customer {}", saved.getId(), customerId);

        FeedbackResponse created = new FeedbackResponse(
                saved.getId(), saved.getCustomer().getId(), saved.getText(), saved.getRating(), saved.getType())
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(@PathVariable String id,
                                                           @RequestBody FeedbackRequest request) {
        if (request.text == null || request.text.isBlank()) {
            FeedbackResponse badRequest = new FeedbackResponse(null, null, null, 0, null)
                    .setMessage("text is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }
        if (request.rating == null) {
            FeedbackResponse badRequest = new FeedbackResponse(null, null, null, 0, null)
                    .setMessage("rating is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }
        if (request.type == null) {
            FeedbackResponse badRequest = new FeedbackResponse(null, null, null, 0, null)
                    .setMessage("type is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
        }
        if (feedbackService.findById(id) == null) {
            log.warn("PATCH /feedback/{} - feedback not found", id);
            FeedbackResponse notFound = new FeedbackResponse(id, null, null, 0, null)
                    .setMessage("Feedback " + id + " not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }

        Feedback updated = feedbackService.update(id, request.text, request.rating, request.type);
        FeedbackResponse response = new FeedbackResponse(
                updated.getId(), updated.getCustomer().getId(), updated.getText(), updated.getRating(), updated.getType())
                .setMessage("Updated");
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        if (feedbackService.findById(id) == null) {
            log.warn("DELETE /feedback/{} - feedback not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback " + id + " not found");
        }
        feedbackService.delete(id);
        log.info("DELETE /feedback/{} - feedback deleted", id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback " + id + " deleted");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping
    public ResponseEntity<String> deleteAllFeedback() {
        feedbackService.deleteAll();
        log.info("DELETE /feedback - all feedback deleted");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("All feedback deleted");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<FeedbackResponse> handleUnreadableBody() {
        FeedbackResponse badRequest = new FeedbackResponse(null, null, null, 0, null)
                .setMessage("Invalid request body: type must be PRAISE, COMPLAIN or SUGGESTION and rating must be a number");
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(badRequest);
    }
}