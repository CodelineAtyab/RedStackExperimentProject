package com.employee.api.controllers;

import com.employee.api.models.Feedback;
import com.employee.api.services.CustomerService;
import com.employee.api.services.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping(path = "/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerService customerService;

    // POST feedback
    @PostMapping
    public ResponseEntity<?> addFeedback(@RequestBody Feedback newFeedback) {
        if (!customerService.customerExists(newFeedback.customerId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer " + newFeedback.customerId + " not found");
        }
        Feedback feedback = feedbackService.addFeedback(newFeedback);
        return ResponseEntity.ok(feedback);
    }

    // GET all feedback
    @GetMapping
    public ResponseEntity<ArrayList<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    // GET feedback by ID
    @GetMapping(path = "/{id}")
    public ResponseEntity<?> getSpecificFeedback(@PathVariable String id) {
        Feedback feedback = feedbackService.getSpecificFeedback(id);
        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback " + id + " not found");
        }
        return ResponseEntity.ok(feedback);
    }

    // PUT feedback
    @PutMapping(path = "/{id}")
    public ResponseEntity<?> updateFeedback(@PathVariable String id, @RequestBody Feedback updatedFeedback) {
        if (feedbackService.getSpecificFeedback(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback " + id + " not found");
        }

        if (!customerService.customerExists(updatedFeedback.customerId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer " + updatedFeedback.customerId + " not found");
        }
        Feedback feedback = feedbackService.updateFeedback(id, updatedFeedback);
        return ResponseEntity.ok(feedback);
    }

    // DELETE feedback
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {
        Feedback feedback = feedbackService.deleteFeedback(id);
        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Feedback " + id + " not found");
        }
        return ResponseEntity.ok(feedback);
    }
}