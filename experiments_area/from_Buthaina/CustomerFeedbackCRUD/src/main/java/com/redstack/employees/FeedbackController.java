package com.redstack.employees;

import com.redstack.employees.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    // POST
    @PostMapping
    public ResponseEntity<?> addFeedback(@RequestBody Feedback feedback) {

        if (feedback.getId() == null || feedback.getCustomerId() == null) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message",
                            "Feedback ID and Customer ID are required"));
        }

        Feedback created = feedbackService.addFeedback(feedback);

        if (created == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Customer not found"));
        }

        return ResponseEntity.status(201).body(created);
    }

    // GET all feedback
    @GetMapping
    public ResponseEntity<?> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    // GET feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {
            return ResponseEntity.status(404)
                    .body(Map.of("message", "Feedback not found"));
        }

        return ResponseEntity.ok(feedback);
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