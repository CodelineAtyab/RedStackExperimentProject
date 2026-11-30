package com.abdullah.employees;

import com.abdullah.employees.dto.FeedbackRequest;
import com.abdullah.employees.dto.FeedbackResponse;
import com.abdullah.employees.service.CustomerService;
import com.abdullah.employees.service.FeedbackService;

import java.util.ArrayList;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerService customerService;

    @PostMapping
    public ResponseEntity<?> addFeedback(@RequestBody(required = false) FeedbackRequest request) {
        String error = feedbackValidationError(request);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("message", error));
        }

        Feedback feedback = new Feedback();
        feedback.id = UUID.randomUUID().toString();
        feedback.message = request.message;
        feedback.customerId = request.customerId;
        feedback.type = request.type;

        Feedback saved = feedbackService.addFeedback(feedback);
        FeedbackResponse response = new FeedbackResponse(
                saved.id, saved.message, saved.customerId, saved.type);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<ArrayList<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable("id") String id) {
        Feedback feedback = feedbackService.findFeedback(id).orElse(null);
        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new FeedbackResponse(null, "Feedback " + id + " not found", null, null));
        }

        return ResponseEntity.ok(new FeedbackResponse(
                feedback.id, feedback.message, feedback.customerId, feedback.type));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable("id") String id,
            @RequestBody(required = false) FeedbackRequest request) {
        String error = feedbackValidationError(request);
        if (error != null) {
            return ResponseEntity.badRequest().body(Map.of("message", error));
        }
        if (feedbackService.findFeedback(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Feedback " + id + " not found"));
        }

        Feedback feedback = new Feedback();
        feedback.message = request.message;
        feedback.customerId = request.customerId;
        feedback.type = request.type;
        return ResponseEntity.ok(feedbackService.updateFeedback(id, feedback));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteFeedback(@PathVariable("id") String id) {
        if (feedbackService.findFeedback(id).isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Feedback " + id + " not found"));
        }

        return ResponseEntity.accepted().body(feedbackService.deleteFeedback(id));
    }

    private String feedbackValidationError(FeedbackRequest request) {
        if (request == null || request.message == null || request.message.isBlank()) {
            return "message is required";
        }
        if (request.type == null) {
            return "type is required";
        }
        if (request.customerId == null || request.customerId.isBlank()) {
            return "customerId is required";
        }
        if (!customerService.customerExists(request.customerId)) {
            return "Customer " + request.customerId + " does not exist";
        }
        return null;
    }
}
