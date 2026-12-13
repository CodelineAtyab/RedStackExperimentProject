
package com.redstack.employees;

import com.redstack.employees.service.FeedbackService;
import com.redstack.employees.dto.FeedbackRequest;
import com.redstack.employees.dto.FeedbackResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;
import java.util.Map;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    // 1. Create feedback
    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestBody FeedbackRequest request) {

        if (request.getMessage() == null ||
                request.getMessage().isBlank()) {

            return ResponseEntity.badRequest().body(
                    new FeedbackResponse(null, null, request.getCustomerId())
                            .setStatusMessage("Feedback message is required"));
        }

        if (request.getCustomerId() == null ||
                request.getCustomerId().isBlank()) {

            return ResponseEntity.badRequest().body(
                    new FeedbackResponse(null, null, null)
                            .setStatusMessage("Customer ID is required"));
        }

        Feedback feedback = new Feedback();

        feedback.setId(UUID.randomUUID().toString());
        feedback.setMessage(request.getMessage());
        feedback.setCustomerId(request.getCustomerId());

        Feedback created = feedbackService.addFeedback(feedback);

        if (created == null) {

            return ResponseEntity.badRequest().body(
                    new FeedbackResponse(null, null, request.getCustomerId())
                            .setStatusMessage("Customer not found"));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new FeedbackResponse(
                        created.getId(),
                        created.getMessage(),
                        created.getCustomerId())
                        .setStatusMessage("Created"));
    }

    // 2. Get all feedback
    @GetMapping
    public ResponseEntity<?> getAllFeedback() {

        return ResponseEntity.ok(
                feedbackService.getAllFeedback());
    }

    // 3. Get feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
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

    // 4. Update feedback
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody Feedback updatedFeedback) {

        if (updatedFeedback.getMessage() == null ||
                updatedFeedback.getMessage().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Feedback message is required"));
        }

        if (updatedFeedback.getCustomerId() == null ||
                updatedFeedback.getCustomerId().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Customer ID is required"));
        }

        if (!feedbackService.customerExists(
                updatedFeedback.getCustomerId())) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Customer not found"));
        }

        if (feedbackService.getFeedbackById(id) == null) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Feedback not found"));
        }

        Feedback feedback =
                feedbackService.updateFeedback(id, updatedFeedback);

        return ResponseEntity.ok(feedback);
    }

    // 5. Delete feedback
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(
            @PathVariable String id) {

        if (!feedbackService.deleteFeedback(id)) {

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Feedback not found"));
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("message", "Feedback deleted successfully"));
    }
}
