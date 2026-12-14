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
@RequestMapping({"/feedback", "/feedbacks"})
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    // 1. Create feedback
    @PostMapping
    public ResponseEntity<?> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = true)
            String customerId,
            @RequestBody FeedbackRequest request) {

        // Check missing or blank header
        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "X-Customer-Id header is required"));
        }

        // Check if customer exists
        if (!feedbackService.customerExists(customerId)) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Customer " + customerId + " does not exist"));
        }

        // Check comment
        if (request.getComment() == null ||
                request.getComment().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Comment is required"));
        }

        // Check feedback type
        if (request.getType() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Type is required"));
        }

        // Create feedback
        Feedback feedback = new Feedback();

        feedback.setId(UUID.randomUUID().toString());
        feedback.setMessage(request.getComment());
        feedback.setCustomerId(customerId);
        feedback.setType(request.getType());

        Feedback created = feedbackService.addFeedback(feedback);

        if (created == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Customer not found"));
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(
                new FeedbackResponse(
                        created.getId(),
                        created.getMessage(),
                        created.getCustomerId(),
                        created.getType())
                        .setStatusMessage("Created"));
    }

    // 2. Get all feedback
    // 2. Get all feedback
    @GetMapping
    public ResponseEntity<?> getAllFeedback() {

        return ResponseEntity.ok(
                feedbackService.getAllFeedback()
                        .stream()
                        .map(feedback -> new FeedbackResponse(
                                feedback.getId(),
                                feedback.getMessage(),
                                feedback.getCustomerId(),
                                feedback.getType()))
                        .toList());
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
                        feedback.getCustomerId(),
                        feedback.getType())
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
                    .body(Map.of("message",
                            "Feedback message is required"));
        }

        if (updatedFeedback.getCustomerId() == null ||
                updatedFeedback.getCustomerId().isBlank()) {

            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Customer ID is required"));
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
                .body(Map.of("message",
                        "Feedback deleted successfully"));
    }
}