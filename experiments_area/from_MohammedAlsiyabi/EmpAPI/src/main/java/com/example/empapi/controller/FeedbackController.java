
package com.example.empapi.controller;

import com.example.empapi.dto.FeedbackRequest;
import com.example.empapi.dto.FeedbackResponse;
import com.example.empapi.model.Feedback;
import com.example.empapi.service.CustomerService;
import com.example.empapi.service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
        List<FeedbackResponse> responses = feedbackService.findAll().stream()
                .map((feedback) -> new FeedbackResponse(
                        feedback.getId(), feedback.getCustomerId(), feedback.getText(), feedback.getRating()))
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(@PathVariable String id) {
        Feedback feedback = feedbackService.findById(id);
        if (feedback == null) {
            FeedbackResponse notFound = new FeedbackResponse(id, null, null, 0)
                    .setMessage("Feedback " + id + " not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }
        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(), feedback.getCustomerId(), feedback.getText(), feedback.getRating())
                .setMessage("Feedback exists");
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestHeader("X-Customer-Id") String customerId,
            @RequestBody FeedbackRequest request) {
        if (customerId == null || customerId.isBlank()) {
            return badRequest("X-Customer-Id header is required");
        }
        ResponseEntity<FeedbackResponse> bodyProblem = checkTextAndRating(request);
        if (bodyProblem != null) {
            return bodyProblem;
        }
        if (customerService.findById(customerId) == null) {
            return badRequest("customer " + customerId + " does not exist");
        }

        Feedback feedback = new Feedback(customerId, request.text, request.rating);
        Feedback saved = feedbackService.create(feedback);

        FeedbackResponse response = new FeedbackResponse(
                saved.getId(), saved.getCustomerId(), saved.getText(), saved.getRating())
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(@PathVariable String id,
                                                           @RequestBody FeedbackRequest request) {
        ResponseEntity<FeedbackResponse> bodyProblem = checkTextAndRating(request);
        if (bodyProblem != null) {
            return bodyProblem;
        }
        if (feedbackService.findById(id) == null) {
            FeedbackResponse notFound = new FeedbackResponse(id, null, null, 0)
                    .setMessage("Feedback " + id + " not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }

        Feedback updated = feedbackService.update(id, request.text, request.rating);
        FeedbackResponse response = new FeedbackResponse(
                updated.getId(), updated.getCustomerId(), updated.getText(), updated.getRating())
                .setMessage("Updated");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        if (feedbackService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback " + id + " not found");
        }
        feedbackService.delete(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback " + id + " deleted");
    }

    @DeleteMapping
    public ResponseEntity<String> deleteAllFeedback() {
        feedbackService.deleteAll();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("All feedback deleted");
    }

    private ResponseEntity<FeedbackResponse> checkTextAndRating(FeedbackRequest request) {
        if (request.text == null || request.text.isBlank()) {
            return badRequest("text is required");
        }
        if (request.rating == null) {
            return badRequest("rating is required");
        }
        return null;
    }

    private ResponseEntity<FeedbackResponse> badRequest(String message) {
        FeedbackResponse response = new FeedbackResponse(null, null, null, 0).setMessage(message);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }
}
