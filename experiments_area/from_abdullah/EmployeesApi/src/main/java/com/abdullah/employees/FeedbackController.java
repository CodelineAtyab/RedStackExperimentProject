package com.abdullah.employees;

import com.abdullah.employees.dto.FeedbackRequest;
import com.abdullah.employees.dto.FeedbackResponse;
import com.abdullah.employees.service.CustomerService;
import com.abdullah.employees.service.FeedbackService;

import java.util.List;
import java.util.Map;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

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

        feedback.message = request.message;

        feedback.type = request.type;

        Feedback saved = feedbackService.addFeedback(feedback, request.customerId);
        FeedbackResponse response = new FeedbackResponse(
                saved.id, saved.message, saved.getCustomerId(), saved.type);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedback() {
        return ResponseEntity.ok(feedbackService.getAllFeedback());
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Feedback>> getFeedbackByType(@PathVariable("type") FeedbackType type) {
        List<Feedback> feedback = feedbackService.getFeedbackByType(type);
        log.info("Feedback type search returned {} results for {}", feedback.size(), type);
        return ResponseEntity.ok(feedback);
    }

    @GetMapping("/customer")
    public ResponseEntity<List<Feedback>> getFeedbackByCustomerName(@RequestParam("name") String name) {
        if (name.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        List<Feedback> feedback = feedbackService.getFeedbackByCustomerName(name);
        if (feedback.isEmpty()) {
            log.warn("Feedback customer-name search returned {} results", feedback.size());
        }
        return ResponseEntity.ok(feedback);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable("id") String id) {
        Feedback feedback = feedbackService.findFeedback(id).orElse(null);
        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new FeedbackResponse(null, "Feedback " + id + " not found", null, null));
        }

        return ResponseEntity.ok(new FeedbackResponse(
                feedback.id, feedback.message, feedback.getCustomerId(), feedback.type));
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

        feedback.type = request.type;
        return ResponseEntity.ok(feedbackService.updateFeedback(id, feedback, request.customerId));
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
