package com.redstack.employees;

import com.redstack.employees.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.redstack.employees.dto.FeedbackRequest;
import com.redstack.employees.dto.FeedbackResponse;
import java.util.UUID;
import java.util.Map;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    // POST
    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestBody FeedbackRequest request) {

        Feedback feedback = new Feedback();

        feedback.setId(UUID.randomUUID().toString());
        feedback.setMessage(request.getMessage());
        feedback.setCustomerId(request.getCustomerId());

        Feedback created = feedbackService.addFeedback(feedback);

        if (created == null) {
            return ResponseEntity.status(404).body(
                    new FeedbackResponse(null, null, request.getCustomerId())
                            .setStatusMessage("Customer not found"));
        }

        return ResponseEntity.status(201).body(
                new FeedbackResponse(
                        created.getId(),
                        created.getMessage(),
                        created.getCustomerId())
                        .setStatusMessage("Created"));
    }

    // GET all feedback
    @GetMapping
    public ResponseEntity<?> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    // GET feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {
            return ResponseEntity.status(404).body(
                    new FeedbackResponse(id, null, null)
                            .setStatusMessage("Feedback not found"));
        }

        return ResponseEntity.ok(
                new FeedbackResponse(
                        feedback.getId(),
                        feedback.getMessage(),
                        feedback.getCustomerId())
                        .setStatusMessage("Feedback exists"));
    }
    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody Feedback updatedFeedback) {

        if (feedbackService.getFeedbackById(id) == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Feedback not found"));
        }

        Feedback feedback = feedbackService.updateFeedback(id, updatedFeedback);

        if (feedback == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Customer not found"));
        }

        return ResponseEntity.ok(feedback);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {

        if (!feedbackService.deleteFeedback(id)) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Feedback not found"));
        }

        return ResponseEntity.ok(
                Map.of("message", "Feedback deleted successfully"));
    }
}