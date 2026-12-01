package org.example;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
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

    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<FeedbackResponse> result = new ArrayList<>();
        for (Feedback f : feedbackService.getAllFeedbacks()) {
            result.add(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId())
                    .setStatusMessage("Feedback exists"));
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable String id) {
        Feedback f = findFeedbackOrNull(id);
        if (f == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FeedbackResponse(id, null, null).setStatusMessage("Feedback " + id + " not found"));
        }
        return ResponseEntity.ok(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId())
                .setStatusMessage("Feedback exists"));
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> createFeedback(@RequestBody FeedbackRequest req) {
        if (req == null || req.message == null || req.message.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(null, req != null ? req.message : null, req != null ? req.customerId : null)
                            .setStatusMessage("id is required"));
        }
        if (isBlank(req.message)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(req.id, null, req.customerId)
                            .setStatusMessage("message is required"));
        }
        if (isBlank(req.customerId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(req.id, req.message, null)
                            .setStatusMessage("customerId is required"));
        }

        if (req.type == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(req.id, req.message, req.customerId)
                            .setStatusMessage("type is required"));
        }

        if (findCustomerOrNull(req.customerId) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(req.id, req.message, req.customerId)
                            .setStatusMessage("Customer " + req.customerId + " does not exist"));
        }

        Feedback f = feedbackService.createFeedback(req.id, req.message, req.customerId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId())
                        .setStatusMessage("Created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(@PathVariable String id, @RequestBody FeedbackRequest req) {
        if (req == null || isBlank(req.message)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(id, null, req != null ? req.customerId : null)
                            .setStatusMessage("message is required"));
        }
        if (!isBlank(req.customerId) && findCustomerOrNull(req.customerId) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(id, req.message, req.customerId)
                            .setStatusMessage("Customer " + req.customerId + " does not exist"));
        }

        Feedback existing = findFeedbackOrNull(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FeedbackResponse(id, null, null).setStatusMessage("Feedback " + id + " not found"));
        }

        Feedback f = feedbackService.updateFeedback(id, req.message);
        return ResponseEntity.ok(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId())
                .setStatusMessage("Updated"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        Feedback existing = findFeedbackOrNull(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback " + id + " not found");
        }

        feedbackService.deleteFeedback(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body("Feedback " + id + " deleted");
    }

    private Feedback findFeedbackOrNull(String id) {
        for (Feedback f : feedbackService.getAllFeedbacks()) {
            if (id.equals(f.getId())) {
                return f;
            }
        }
        return null;
    }

    private Customer findCustomerOrNull(String id) {
        for (Customer c : customerService.getAllCustomers()) {
            if (id.equals(c.getId())) {
                return c;
            }
        }
        return null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}