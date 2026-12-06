package com.redstack.customeridinheader.controller;

import com.redstack.customeridinheader.dto.FeedbackRequest;
import com.redstack.customeridinheader.dto.FeedbackResponse;
import com.redstack.customeridinheader.model.Feedback;
import com.redstack.customeridinheader.service.CustomerService;
import com.redstack.customeridinheader.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(@PathVariable String id) {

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


    @PostMapping
    public ResponseEntity<?> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody FeedbackRequest feedbackRequest) {

        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.badRequest().body("Customer ID is required");
        }

        if (customerService.getSpecificCustomer(customerId) == null) {
            return ResponseEntity.badRequest()
                    .body("customer " + customerId + " does not exist");
        }

        if (feedbackRequest.getComment() == null ||
                feedbackRequest.getComment().isBlank()) {
            return ResponseEntity.badRequest().body("comment is required");
        }

        if (feedbackRequest.getType() == null) {
            return ResponseEntity.badRequest().body("type is required");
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


    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackRequest feedbackRequest) {

        Feedback feedback = feedbackService.getSpecificFeedback(id);

        if (feedback == null) {
            return ResponseEntity.notFound().build();
        }

        if (feedbackRequest.getComment() == null ||
                feedbackRequest.getComment().isBlank() ||
                feedbackRequest.getType() == null ||
                feedbackRequest.getBelongsToId() == null ||
                feedbackRequest.getBelongsToId().isBlank()) {
            return ResponseEntity.badRequest().build();
        }

        if (customerService.getSpecificCustomer(feedbackRequest.getBelongsToId()) == null) {
            return ResponseEntity.badRequest().build();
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

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable String id) {

        Feedback feedback = feedbackService.getSpecificFeedback(id);

        if (feedback == null) {
            return ResponseEntity.notFound().build();
        }

        feedbackService.deleteFeedback(id);

        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}