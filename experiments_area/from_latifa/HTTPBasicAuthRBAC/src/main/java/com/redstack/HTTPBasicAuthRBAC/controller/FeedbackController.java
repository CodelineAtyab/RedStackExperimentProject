package com.redstack.httpbasicauthrbac.controller;

import com.redstack.httpbasicauthrbac.dto.FeedbackRequest;
import com.redstack.httpbasicauthrbac.dto.FeedbackResponse;
import com.redstack.httpbasicauthrbac.model.Feedback;
import com.redstack.httpbasicauthrbac.service.CustomerService;
import com.redstack.httpbasicauthrbac.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.UUID;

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
            response.setBelongsToId(feedback.getBelongsToId());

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
        response.setBelongsToId(feedback.getBelongsToId());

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

        if (customerService.getSpecificCustomer(customerId) == null) {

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

        feedback.setId(UUID.randomUUID().toString());
        feedback.setComment(feedbackRequest.getComment());
        feedback.setType(feedbackRequest.getType());
        feedback.setBelongsToId(customerId);

        feedbackService.addFeedback(feedback);

        FeedbackResponse response = new FeedbackResponse();

        response.setId(feedback.getId());
        response.setComment(feedback.getComment());
        response.setType(feedback.getType());
        response.setBelongsToId(feedback.getBelongsToId());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update feedback
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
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

        if (feedbackRequest.getBelongsToId() == null ||
                feedbackRequest.getBelongsToId().isBlank()) {

            return ResponseEntity.badRequest()
                    .body("Customer ID is required");
        }

        if (customerService.getSpecificCustomer(
                feedbackRequest.getBelongsToId()) == null) {

            return ResponseEntity.badRequest()
                    .body("Customer " +
                            feedbackRequest.getBelongsToId() +
                            " does not exist");
        }

        feedback.setComment(feedbackRequest.getComment());
        feedback.setType(feedbackRequest.getType());
        feedback.setBelongsToId(feedbackRequest.getBelongsToId());

        feedbackService.updateFeedback(feedback);

        FeedbackResponse response = new FeedbackResponse();

        response.setId(feedback.getId());
        response.setComment(feedback.getComment());
        response.setType(feedback.getType());
        response.setBelongsToId(feedback.getBelongsToId());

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