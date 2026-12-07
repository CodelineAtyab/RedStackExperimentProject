package com.redstack.swaggerjpaoracle.controller;

import com.redstack.swaggerjpaoracle.dto.FeedbackRequest;
import com.redstack.swaggerjpaoracle.dto.FeedbackResponse;
import com.redstack.swaggerjpaoracle.model.Customer;
import com.redstack.swaggerjpaoracle.model.Feedback;
import com.redstack.swaggerjpaoracle.service.CustomerService;
import com.redstack.swaggerjpaoracle.service.FeedbackService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerService customerService;

    // Get all feedback
    @GetMapping
    public ResponseEntity<ArrayList<FeedbackResponse>> getAllFeedbacks() {

        ArrayList<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbackService.getAllFeedbacks()) {

            FeedbackResponse response = new FeedbackResponse();

            response.setId(feedback.getId());
            response.setComment(feedback.getComment());
            response.setType(feedback.getType());
            response.setBelongsToId(feedback.getCustomer().getId());

            responses.add(response);
        }

        return ResponseEntity.ok(responses);
    }

    // Get feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getSpecificFeedback(id);

        if (feedback == null) {
            return ResponseEntity.notFound().build();
        }

        FeedbackResponse response = new FeedbackResponse();

        response.setId(feedback.getId());
        response.setComment(feedback.getComment());
        response.setType(feedback.getType());
        response.setBelongsToId(feedback.getCustomer().getId());

        return ResponseEntity.ok(response);
    }

    // Add feedback using customer ID from the header
    @PostMapping
    public ResponseEntity<?> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false)
            String customerId,
            @RequestBody(required = false)
            FeedbackRequest feedbackRequest) {

        if (customerId == null || customerId.isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Customer ID is required");
        }

        Customer customer = customerService.getSpecificCustomer(customerId);

        if (customer == null) {

            return ResponseEntity.badRequest()
                    .body("Customer " + customerId + " does not exist");
        }

        if (feedbackRequest == null ||
                feedbackRequest.getComment() == null ||
                feedbackRequest.getComment().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Comment is required");
        }

        if (feedbackRequest.getType() == null) {

            return ResponseEntity.badRequest()
                    .body("Type is required");
        }

        Feedback feedback = new Feedback();

        feedback.setComment(feedbackRequest.getComment());
        feedback.setType(feedbackRequest.getType());
        feedback.setCustomer(customer);

        feedback = feedbackService.addFeedback(feedback);

        FeedbackResponse response = new FeedbackResponse();

        response.setId(feedback.getId());
        response.setComment(feedback.getComment());
        response.setType(feedback.getType());
        response.setBelongsToId(feedback.getCustomer().getId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update feedback
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestHeader(value = "X-Customer-Id", required = false)
            String customerId,
            @RequestBody(required = false)
            FeedbackRequest feedbackRequest) {

        Feedback feedback = feedbackService.getSpecificFeedback(id);

        if (feedback == null) {
            return ResponseEntity.notFound().build();
        }

        if (feedbackRequest == null ||
                feedbackRequest.getComment() == null ||
                feedbackRequest.getComment().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Comment is required");
        }

        if (feedbackRequest.getType() == null) {

            return ResponseEntity.badRequest()
                    .body("Type is required");
        }

        if (customerId == null || customerId.isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Customer ID is required");
        }

        Customer customer = customerService.getSpecificCustomer(customerId);

        if (customer == null) {

            return ResponseEntity.badRequest()
                    .body("Customer " + customerId + " does not exist");
        }

        feedback.setComment(feedbackRequest.getComment());
        feedback.setType(feedbackRequest.getType());
        feedback.setCustomer(customer);

        feedback = feedbackService.updateFeedback(feedback);

        FeedbackResponse response = new FeedbackResponse();

        response.setId(feedback.getId());
        response.setComment(feedback.getComment());
        response.setType(feedback.getType());
        response.setBelongsToId(feedback.getCustomer().getId());

        return ResponseEntity.ok(response);
    }

    // Delete feedback
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getSpecificFeedback(id);

        if (feedback == null) {
            return ResponseEntity.notFound().build();
        }

        feedbackService.deleteFeedback(id);

        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleInvalidFeedbackType(
            HttpMessageNotReadableException exception) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body("Invalid feedback type. Allowed values: PRAISE, COMPLAIN, SUGGESTION");
    }
}