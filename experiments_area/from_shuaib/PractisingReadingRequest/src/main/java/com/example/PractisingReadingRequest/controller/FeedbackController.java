package com.example.PractisingReadingRequest.controller;

import com.example.PractisingReadingRequest.dto.FeedbackRequest;
import com.example.PractisingReadingRequest.dto.FeedbackResponse;
import com.example.PractisingReadingRequest.enums.FeedbackType;
import com.example.PractisingReadingRequest.model.Customer;
import com.example.PractisingReadingRequest.model.Feedback;
import com.example.PractisingReadingRequest.service.CustomerService;
import com.example.PractisingReadingRequest.service.FeedbackService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    private final FeedbackService feedbackService;
    private final CustomerService customerService;

    public FeedbackController(FeedbackService feedbackService, CustomerService customerService) {
        this.feedbackService = feedbackService;
        this.customerService = customerService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<FeedbackResponse> result = toResponses(feedbackService.findAll());
        log.info("GET /feedbacks - returned {} feedbacks", result.size());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<FeedbackResponse>> getByType(@PathVariable FeedbackType type) {
        List<FeedbackResponse> result = toResponses(feedbackService.findByType(type));
        if (result.isEmpty()) {
            log.warn("GET /feedbacks/type/{} - no feedback of this type", type);
        } else {
            log.info("Found {} feedbacks of type {}", result.size(), type);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/customer")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<FeedbackResponse>> getByCustomerName(@RequestParam String name) {
        List<FeedbackResponse> result = toResponses(feedbackService.findByCustomerName(name));
        if (result.isEmpty()) {
            log.warn("GET /feedbacks/customer - no feedback found for customer name '{}'", name);
        } else {
            log.info("Found {} feedbacks for customer '{}'", result.size(), name);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<FeedbackResponse> getFeedback(@PathVariable String id) {
        Feedback feedback = feedbackService.findById(id);
        if (feedback == null) {
            log.warn("GET /feedbacks/{} - feedback not found", id);
            return error(HttpStatus.NOT_FOUND, id, "feedback " + id + " not found");
        }
        return ResponseEntity.ok(toResponse(feedback).setMessage("Feedback exists"));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            log.warn("POST /feedbacks - X-Customer-Id header missing");
            return error(HttpStatus.BAD_REQUEST, null, "X-Customer-Id header is required");
        }
        if (request.comment == null || request.comment.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, null, "comment is required");
        }
        if (request.type == null) {
            return error(HttpStatus.BAD_REQUEST, null, "type is required");
        }

        Customer customer = customerService.findById(customerId);
        if (customer == null) {
            log.warn("POST /feedbacks - customer {} does not exist", customerId);
            return error(HttpStatus.BAD_REQUEST, null, "customer " + customerId + " does not exist");
        }

        Feedback saved = feedbackService.create(customer, request.comment, request.type);
        log.info("POST /feedbacks - created feedback {} for customer {}", saved.getId(), customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved).setMessage("Feedback received"));
    }

    @PatchMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeedbackResponse> updateFeedback(@PathVariable String id,
                                                           @RequestBody FeedbackRequest request) {
        if (request.comment == null || request.comment.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, id, "comment is required");
        }
        if (request.type == null) {
            return error(HttpStatus.BAD_REQUEST, id, "type is required");
        }
        Feedback updated = feedbackService.update(id, request.comment, request.type);
        if (updated == null) {
            log.warn("PATCH /feedbacks/{} - feedback not found", id);
            return error(HttpStatus.NOT_FOUND, id, "feedback " + id + " not found");
        }
        return ResponseEntity.ok(toResponse(updated).setMessage("Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        boolean deleted = feedbackService.delete(id);
        if (!deleted) {
            log.warn("DELETE /feedbacks/{} - feedback not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("feedback " + id + " not found");
        }
        log.info("DELETE /feedbacks/{} - deleted", id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("feedback " + id + " deleted");
    }

    @DeleteMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteAllFeedback() {
        feedbackService.deleteAll();
        log.info("DELETE /feedbacks - all feedback deleted");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("all feedback deleted");
    }

    private List<FeedbackResponse> toResponses(List<Feedback> feedbacks) {
        List<FeedbackResponse> result = new ArrayList<>();
        for (Feedback f : feedbacks) {
            result.add(toResponse(f).setMessage("Feedback exists"));
        }
        return result;
    }

    private FeedbackResponse toResponse(Feedback f) {
        return new FeedbackResponse(f.getId(), f.getText(), f.getType(), f.getCustomerId());
    }

    private ResponseEntity<FeedbackResponse> error(HttpStatus status, String id, String message) {
        return ResponseEntity.status(status).body(new FeedbackResponse(id, null, null, null).setMessage(message));
    }
}