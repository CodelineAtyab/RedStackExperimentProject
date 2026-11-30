package com.example.DTOPractice.controller;

import com.example.DTOPractice.dto.FeedbackRequest;
import com.example.DTOPractice.dto.FeedbackResponse;
import com.example.DTOPractice.model.Feedback;
import com.example.DTOPractice.service.CustomerService;
import com.example.DTOPractice.service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final CustomerService customerService;

    public FeedbackController(FeedbackService feedbackService, CustomerService customerService) {
        this.feedbackService = feedbackService;
        this.customerService = customerService;
    }

    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<FeedbackResponse> result = new ArrayList<>();
        for (Feedback f : feedbackService.findAll()) {
            result.add(toResponse(f).setMessage("Feedback exists"));
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(@PathVariable String id) {
        Feedback feedback = feedbackService.findById(id);
        if (feedback == null) {
            return error(HttpStatus.NOT_FOUND, id, "feedback " + id + " not found");
        }
        return ResponseEntity.ok(toResponse(feedback).setMessage("Feedback exists"));
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(@RequestBody FeedbackRequest request) {
        if (request.text == null || request.text.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, null, "text is required");
        }
        if (request.type == null) {
            return error(HttpStatus.BAD_REQUEST, null, "type is required");
        }
        if (request.customerId == null || request.customerId.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, null, "customerId is required");
        }
        if (customerService.findById(request.customerId) == null) {
            return error(HttpStatus.BAD_REQUEST, null,
                    "customer " + request.customerId + " does not exist");
        }

        Feedback saved = feedbackService.create(request.customerId, request.text, request.type);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved).setMessage("Feedback received"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(@PathVariable String id,
                                                           @RequestBody FeedbackRequest request) {
        if (request.text == null || request.text.isBlank()) {
            return error(HttpStatus.BAD_REQUEST, id, "text is required");
        }
        if (request.type == null) {
            return error(HttpStatus.BAD_REQUEST, id, "type is required");
        }
        Feedback updated = feedbackService.update(id, request.text, request.type);
        if (updated == null) {
            return error(HttpStatus.NOT_FOUND, id, "feedback " + id + " not found");
        }
        return ResponseEntity.ok(toResponse(updated).setMessage("Updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        boolean deleted = feedbackService.delete(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("feedback " + id + " not found");
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("feedback " + id + " deleted");
    }

    @DeleteMapping
    public ResponseEntity<String> deleteAllFeedback() {
        feedbackService.deleteAll();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("all feedback deleted");
    }

    private FeedbackResponse toResponse(Feedback f) {
        return new FeedbackResponse(f.getId(), f.getCustomerId(), f.getText(), f.getType());
    }

    private ResponseEntity<FeedbackResponse> error(HttpStatus status, String id, String message) {
        return ResponseEntity.status(status).body(new FeedbackResponse(id, null, null, null).setMessage(message));
    }
}