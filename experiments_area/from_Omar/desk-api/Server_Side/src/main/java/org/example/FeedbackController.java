package org.example;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<FeedbackResponse> result = new ArrayList<>();
        for (Feedback f : feedbackService.getAllFeedbacks()) {
            result.add(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId(), f.getType())
                    .setStatusMessage("Feedback exists"));
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable String id) {
        Feedback f = findFeedbackOrNull(id);
        if (f == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FeedbackResponse(id, null, null).setStatusMessage("Feedback " + id + " not found"));
        }
        return ResponseEntity.ok(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId(), f.getType())
                .setStatusMessage("Feedback exists"));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<FeedbackResponse> createFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody(required = false) FeedbackRequest req) {

        if (isBlank(customerId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(null, null, null)
                            .setStatusMessage("X-Customer-Id header is required"));
        }
        if (findCustomerOrNull(customerId) == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(null, null, customerId)
                            .setStatusMessage("customer " + customerId + " does not exist"));
        }
        if (req == null || isBlank(req.comment)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(null, null, customerId)
                            .setStatusMessage("comment is required"));
        }
        if (req.type == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(null, req.comment, customerId)
                            .setStatusMessage("type is required"));
        }

        String id = String.valueOf(feedbackService.getAllFeedbacks().size() + 1);
        Feedback f = feedbackService.createFeedback(id, req.comment, customerId, req.type);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId(), f.getType())
                        .setStatusMessage("Created"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<FeedbackResponse> updateFeedback(@PathVariable String id, @RequestBody FeedbackRequest req) {
        if (req == null || isBlank(req.comment)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(id, null, null)
                            .setStatusMessage("comment is required"));
        }

        Feedback existing = findFeedbackOrNull(id);
        if (existing == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FeedbackResponse(id, null, null).setStatusMessage("Feedback " + id + " not found"));
        }

        Feedback f = feedbackService.updateFeedback(id, req.comment, req.type);
        return ResponseEntity.ok(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId(), f.getType())
                .setStatusMessage("Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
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