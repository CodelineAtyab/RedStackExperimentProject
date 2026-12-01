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

    // GET /feedback -> 200 (an empty list is still 200)
    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<FeedbackResponse> responses = feedbackService.findAll().stream()
                .map((feedback) -> new FeedbackResponse(
                        feedback.getId(), feedback.getCustomerId(), feedback.getText(), feedback.getRating()))
                .toList();
        return ResponseEntity.ok(responses);
    }

    // GET /feedback/{id} -> 200 or 404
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

    // POST /feedback -> 201 or 400 (a customerId that points to nothing is a body problem = 400)
    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(@RequestBody FeedbackRequest request) {
        ResponseEntity<FeedbackResponse> bodyProblem = checkTextAndRating(request);
        if (bodyProblem != null) {
            return bodyProblem;
        }
        if (request.customerId == null || request.customerId.isBlank()) {
            return badRequest("customerId is required");
        }
        if (customerService.findById(request.customerId) == null) {
            return badRequest("customer " + request.customerId + " does not exist");
        }

        // request DTO -> model (by hand)
        Feedback feedback = new Feedback(request.customerId, request.text, request.rating);
        Feedback saved = feedbackService.create(feedback);

        // model -> response DTO (by hand), using the chained method
        FeedbackResponse response = new FeedbackResponse(
                saved.getId(), saved.getCustomerId(), saved.getText(), saved.getRating())
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PATCH /feedback/{id} -> 200, 400 or 404 (400 checks first, then 404)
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

    // DELETE /feedback/{id} -> 202 or 404
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        if (feedbackService.findById(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback " + id + " not found");
        }
        feedbackService.delete(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback " + id + " deleted");
    }

    // DELETE /feedback -> 202
    @DeleteMapping
    public ResponseEntity<String> deleteAllFeedback() {
        feedbackService.deleteAll();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("All feedback deleted");
    }

    // Returns a 400 answer when text or rating is wrong, or null when both are fine.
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
