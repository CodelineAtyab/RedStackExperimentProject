package com.SpringCustomer.feedback.controllers;

import com.SpringCustomer.feedback.dto.FeedbackRequest;
import com.SpringCustomer.feedback.dto.FeedbackResponse;
import com.SpringCustomer.feedback.dto.FeedbackCreateRequest;
import com.SpringCustomer.feedback.models.Customer;
import com.SpringCustomer.feedback.models.Feedback;
import com.SpringCustomer.feedback.services.CustomerService;
import com.SpringCustomer.feedback.services.FeedbackService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping(path = "/feedbacks")
public class FeedbackController {

    @Autowired
    FeedbackService feedbackService;
    @Autowired
    CustomerService customerService;

    // GET - Get all feedback
    @GetMapping
    public ResponseEntity<ArrayList<Feedback>> getAllFeedback() {
        return ResponseEntity.status(HttpStatus.OK).body(feedbackService.getAllFeedback());
    }

    // GET - Get specific feedback by ID
    @GetMapping(path = "/{id}")
    public ResponseEntity<FeedbackResponse> getSpecificFeedback(@PathVariable String id) {
        Feedback fetchedFeedback = feedbackService.getSpecificFeedback(id);
        // Check if feedback exists
        if (fetchedFeedback == null) {
            FeedbackResponse response = new FeedbackResponse(id, null, null, null).setStatusMessage("Feedback not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Convert model to response DTO using object chaining
        FeedbackResponse response = new FeedbackResponse(
                fetchedFeedback.getId(),
                fetchedFeedback.getName(),
                fetchedFeedback.getMessage(),
                null
        ).setStatusMessage("Feedback found successfully");

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // POST - Register new feedback
    // POST - Register new feedback
    @PostMapping
    public ResponseEntity<FeedbackResponse> registerFeedback(@RequestHeader(name = "X-Customer-Id", required = false) String customerId, @RequestBody(required = false) FeedbackCreateRequest request) {

        // Validate the customer ID header
        if (customerId == null || customerId.isBlank()) {
            FeedbackResponse response = new FeedbackResponse(null, null, null, null)
                    .setStatusMessage("X-Customer-Id header is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Check if the customer exists
        Customer customer = customerService.getSpecificCustomer(customerId);

        if (customer == null) {
            FeedbackResponse response = new FeedbackResponse(null, null, null, null)
                    .setStatusMessage("Customer does not exist");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Validate the request body and comment
        if (request == null || request.getComment() == null || request.getComment().isBlank()) {
            FeedbackResponse response = new FeedbackResponse(null, null, null, null)
                    .setStatusMessage("Comment is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Validate the feedback type
        if (request.getType() == null) {
            FeedbackResponse response = new FeedbackResponse(null, null, null, null)
                    .setStatusMessage("Feedback type is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Convert request DTO to model
        Feedback feedback = new Feedback(null, customer.getName(), request.getComment(), request.getType(), customerId);

        // Register feedback using the service
        Feedback registeredFeedback = feedbackService.registerFeedback(feedback);

        // Convert model to response DTO using object chaining
        FeedbackResponse response = new FeedbackResponse(
                registeredFeedback.getId(),
                registeredFeedback.getName(),
                registeredFeedback.getMessage(),
                null
        ).setStatusMessage("Created")
                .setBelongsToId(registeredFeedback.getCustomerId())
                .setType(registeredFeedback.getType());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PATCH - Update existing feedback
    @PatchMapping(path = "/{id}")
    public ResponseEntity<FeedbackResponse> updateExistingFeedback(
            @PathVariable String id,
            @RequestBody(required = false) FeedbackRequest request) {

        // Validate the feedback message
        if (request == null || request.getMessage() == null || request.getMessage().isBlank()) {
            FeedbackResponse response = new FeedbackResponse(id, null, null, null).setStatusMessage("Feedback message is required");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Check if feedback exists
        Feedback existingFeedback = feedbackService.getSpecificFeedback(id);
        if (existingFeedback == null) {
            FeedbackResponse response = new FeedbackResponse(id, null, null, null).setStatusMessage("Feedback not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        // Convert request DTO to model
        Feedback incomingFeedbackObj = new Feedback(
                null,
                existingFeedback.getName(),
                request.getMessage()
        );

        Feedback updatedFeedback = feedbackService.updateExistingFeedback(id, incomingFeedbackObj);

        // Convert model to response DTO
        FeedbackResponse response = new FeedbackResponse(
                updatedFeedback.getId(),
                updatedFeedback.getName(),
                updatedFeedback.getMessage(),
                null
        ).setStatusMessage("Feedback updated successfully");

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // DELETE - Delete specific feedback
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<String> deleteSpecific(@PathVariable String id) {
        Boolean deleted = feedbackService.deleteSpecific(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback not found");
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Feedback deleted successfully");
    }

    // DELETE - Delete all feedback
    @DeleteMapping
    public ResponseEntity<String> deleteAll() {
        feedbackService.deleteAll();
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("All feedback deleted successfully");
    }
}