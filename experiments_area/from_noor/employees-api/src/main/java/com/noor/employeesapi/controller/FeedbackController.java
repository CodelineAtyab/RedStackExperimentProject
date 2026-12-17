
package com.noor.employeesapi.controller;

import com.noor.employeesapi.dto.FeedbackRequest;
import com.noor.employeesapi.dto.FeedbackResponse;
import com.noor.employeesapi.dto.FeedbackCreateRequest;
import com.noor.employeesapi.model.Customer;
import com.noor.employeesapi.model.Feedback;
import com.noor.employeesapi.enums.FeedbackType;
import com.noor.employeesapi.service.CustomerService;
import com.noor.employeesapi.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerService customerService;

    private FeedbackResponse toResponse(Feedback feedback) {
        FeedbackResponse response = new FeedbackResponse();
        response.setId(feedback.getId());
        response.setCustomerId(feedback.getByCustomer().getId());
        response.setMessage(feedback.getMessage());
        response.setRating(feedback.getRating());
        response.setType(feedback.getType());
        return response;
    }

    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbackService.getAllFeedback()) {
            responses.add(toResponse(feedback));
        }

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/type")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByType(
            @RequestParam FeedbackType type) {

        List<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbackService.getFeedbackByType(type)) {
            responses.add(toResponse(feedback));
        }

        log.info("Found {} feedbacks of type {}", responses.size(), type);

        if (responses.isEmpty()) {
            log.warn("No feedback found for type {}", type);
        }

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/customer-name")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByCustomerName(
            @RequestParam String name) {

        List<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbackService.getFeedbackByCustomerName(name)) {
            responses.add(toResponse(feedback));
        }

        log.info("Found {} feedbacks for customer {}", responses.size(), name);

        if (responses.isEmpty()) {
            log.warn("No feedback found for customer {}", name);
        }

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedbackById(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {
            log.warn("Feedback with ID {} not found", id);

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback not found");
        }

        return ResponseEntity.ok(toResponse(feedback));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<?> getFeedbackByCustomer(
            @PathVariable String customerId) {

        if (customerService.getCustomerById(customerId) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        List<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbackService.getFeedbackByCustomer(customerId)) {
            responses.add(toResponse(feedback));
        }

        return ResponseEntity.ok(responses);
    }

    @PostMapping
    public ResponseEntity<?> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody FeedbackCreateRequest request) {

        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("X-Customer-Id header is required");
        }

        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Message is required");
        }

        if (request.getRating() == null) {
            return ResponseEntity.badRequest()
                    .body("Rating is required");
        }

        if (request.getType() == null) {
            return ResponseEntity.badRequest()
                    .body("Type is required");
        }

        Customer customer = customerService.getCustomerById(customerId);

        if (customer == null) {
            return ResponseEntity.badRequest()
                    .body("customer " + customerId + " does not exist");
        }

        Feedback feedback = new Feedback(
                customer,
                request.getMessage(),
                request.getRating(),
                request.getType()
        );

        Feedback savedFeedback = feedbackService.addFeedback(feedback);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(savedFeedback));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackRequest request) {

        if (request.getType() == null) {
            return ResponseEntity.badRequest()
                    .body("Type is required");
        }

        if (request.getCustomerId() == null || request.getCustomerId().isBlank()
                || request.getMessage() == null || request.getMessage().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Customer ID and message are required");
        }

        Customer customer = customerService.getCustomerById(
                request.getCustomerId());

        if (customer == null) {
            return ResponseEntity.badRequest()
                    .body("Customer not found");
        }

        Feedback updated = new Feedback(
                customer,
                request.getMessage(),
                request.getRating(),
                request.getType()
        );

        Feedback feedback = feedbackService.updateFeedback(id, updated);

        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback not found");
        }

        return ResponseEntity.ok(toResponse(feedback));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {

        if (feedbackService.deleteFeedback(id)) {
            return ResponseEntity.accepted()
                    .body("Feedback deleted successfully");
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Feedback not found");
    }
}
