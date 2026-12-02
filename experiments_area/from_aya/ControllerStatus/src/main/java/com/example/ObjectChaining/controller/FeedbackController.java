package com.example.ObjectChaining.controller;

import com.example.ObjectChaining.dto.FeedbackRequest;
import com.example.ObjectChaining.dto.FeedbackResponse;
import com.example.ObjectChaining.model.Feedback;
import com.example.ObjectChaining.service.CustomerService;
import com.example.ObjectChaining.service.FeedbackService;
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

    @Autowired
    private CustomerService customerService;

    // POST
    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestBody(required = false) FeedbackRequest request) {

        if (request == null || request.getMessage() == null ||
                request.getMessage().isBlank()) {

            FeedbackResponse response = new FeedbackResponse(
                    null,
                    request == null ? null : request.getMessage(),
                    request == null ? null : request.getCustomerId(),
                    request == null ? null : request.getType(),
                    "Message is required");

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        if (request.getCustomerId() == null ||
                request.getCustomerId().isBlank()) {

            FeedbackResponse response = new FeedbackResponse(
                    null, request.getMessage(), request.getCustomerId(),
                    request.getType(), "Customer ID is required");

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        if (request.getType() == null) {

            FeedbackResponse response = new FeedbackResponse(
                    null, request.getMessage(), request.getCustomerId(),
                    null, "Feedback type is required");

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        if (customerService.getCustomerById(request.getCustomerId()) == null) {

            FeedbackResponse response = new FeedbackResponse(
                    null, request.getMessage(), request.getCustomerId(),
                    request.getType(), "Customer not found");

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        Feedback feedback = new Feedback(
                null,
                request.getMessage(),
                request.getCustomerId(),
                request.getType());

        Feedback newFeedback = feedbackService.addFeedback(feedback);

        FeedbackResponse response = new FeedbackResponse(
                newFeedback.getId(),
                newFeedback.getMessage(),
                newFeedback.getCustomerId(),
                newFeedback.getType(),
                "Created");

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // GET all feedback
    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {

        List<Feedback> feedbackList = feedbackService.getAllFeedback();
        List<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbackList) {

            FeedbackResponse response = new FeedbackResponse(
                    feedback.getId(),
                    feedback.getMessage(),
                    feedback.getCustomerId(),
                    feedback.getType(),
                    "Feedback exists");

            responses.add(response);
        }

        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    // GET feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {

            FeedbackResponse response = new FeedbackResponse(
                    id, null, null, null, "Feedback not found");

            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId(),
                feedback.getType(),
                "Feedback exists");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable String id,
            @RequestBody(required = false) FeedbackRequest request) {

        if (request == null || request.getMessage() == null ||
                request.getMessage().isBlank()) {

            FeedbackResponse response = new FeedbackResponse(
                    id,
                    request == null ? null : request.getMessage(),
                    request == null ? null : request.getCustomerId(),
                    request == null ? null : request.getType(),
                    "Message is required");

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        if (request.getCustomerId() == null ||
                request.getCustomerId().isBlank()) {

            FeedbackResponse response = new FeedbackResponse(
                    id, request.getMessage(), request.getCustomerId(),
                    request.getType(), "Customer ID is required");

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        if (request.getType() == null) {

            FeedbackResponse response = new FeedbackResponse(
                    id, request.getMessage(), request.getCustomerId(),
                    null, "Feedback type is required");

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        // Check customer ID in the request body
        if (customerService.getCustomerById(request.getCustomerId()) == null) {

            FeedbackResponse response = new FeedbackResponse(
                    id, request.getMessage(), request.getCustomerId(),
                    request.getType(), "Customer not found");

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        // Check feedback ID in the URL
        if (feedbackService.getFeedbackById(id) == null) {

            FeedbackResponse response = new FeedbackResponse(
                    id, null, request.getCustomerId(),
                    null, "Feedback not found");

            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        Feedback updatedFeedback = new Feedback(
                id,
                request.getMessage(),
                request.getCustomerId(),
                request.getType());

        Feedback feedback = feedbackService.updateFeedback(id, updatedFeedback);

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId(),
                feedback.getType(),
                "Updated");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {

        if (feedbackService.getFeedbackById(id) == null) {
            return new ResponseEntity<>(
                    "Feedback not found", HttpStatus.NOT_FOUND);
        }

        feedbackService.deleteFeedback(id);

        return new ResponseEntity<>(
                "Feedback " + id + " deleted", HttpStatus.ACCEPTED);
    }
}