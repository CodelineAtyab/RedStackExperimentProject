package com.abdullah.employees;

import com.abdullah.employees.dto.FeedbackRequest;
import com.abdullah.employees.dto.FeedbackResponse;
import com.abdullah.employees.service.FeedbackService;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestBody FeedbackRequest request) {

        Feedback feedback = new Feedback();
        feedback.id = UUID.randomUUID().toString();
        feedback.message = request.message;
        feedback.customerId = request.customerId;

        Feedback saved = feedbackService.addFeedback(feedback);
        FeedbackResponse response = new FeedbackResponse(saved.id, saved.message, saved.customerId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ArrayList<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(
            @PathVariable("id") String id) {

        try {
            Feedback feedback = feedbackService.getFeedback(id);
            FeedbackResponse response = new FeedbackResponse(
                    feedback.id, feedback.message, feedback.customerId);
            return ResponseEntity.ok(response);
        } catch (ResponseStatusException exception) {
            FeedbackResponse response = new FeedbackResponse(null, exception.getReason(), null);
            return ResponseEntity.status(exception.getStatusCode()).body(response);
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Feedback> updateFeedback(
            @PathVariable("id") String id,
            @RequestBody Feedback feedback) {

        return ResponseEntity.ok(
                feedbackService.updateFeedback(id, feedback));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteFeedback(
            @PathVariable("id") String id) {

        return ResponseEntity.ok(feedbackService.deleteFeedback(id));
    }
}
