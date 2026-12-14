package com.example.RestControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Optional;

@RestController
@RequestMapping(path = "/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @GetMapping
    public ArrayList<Feedback> getAllFeedback() {
        return feedbackService.getAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getSpecificFeedback(@PathVariable String id) {
        Optional<Feedback> found = feedbackService.getById(id);

        if (found.isEmpty()) {
            return ResponseEntity.status(404).body("Feedback not found");
        }

        return ResponseEntity.ok(found.get());
    }

    @PostMapping
    public ResponseEntity<?> addNewFeedback(@RequestBody Feedback incomingFeedback) {
        Optional<Feedback> added = feedbackService.add(incomingFeedback);

        if (added.isEmpty()) {
            return ResponseEntity.badRequest().body("Customer does not exist");
        }

        return ResponseEntity.ok(added.get());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(@PathVariable String id, @RequestBody Feedback updatedFeedback) {
        Optional<Feedback> updated = feedbackService.update(id, updatedFeedback);

        if (updated.isEmpty()) {
            return ResponseEntity.status(404).body("Feedback or customer not found");
        }

        return ResponseEntity.ok(updated.get());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {
        boolean deleted = feedbackService.delete(id);

        if (!deleted) {
            return ResponseEntity.status(404).body("Feedback not found");
        }

        return ResponseEntity.ok("Feedback deleted successfully");
    }
}