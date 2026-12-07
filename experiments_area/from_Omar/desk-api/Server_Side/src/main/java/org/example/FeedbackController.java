package org.example;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {
    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    private final FeedbackService feedbackService;
    private final CustomerService customerService;

    public FeedbackController(FeedbackService feedbackService, CustomerService customerService) {
        this.feedbackService = feedbackService;
        this.customerService = customerService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<Feedback> items = feedbackService.getAllFeedbacks();
        log.info("GET /feedback - returned {} feedbacks", items.size());
        List<FeedbackResponse> result = new ArrayList<>();
        for (Feedback f : items) {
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
            log.warn("GET /feedback/{} - feedback not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FeedbackResponse(id, null, null).setStatusMessage("Feedback " + id + " not found"));
        }
        log.info("GET /feedback/{} - returned feedback", id);
        return ResponseEntity.ok(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId(), f.getType())
                .setStatusMessage("Feedback exists"));
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByType(@PathVariable FeedbackType type) {
        List<Feedback> items = feedbackService.getFeedbackByType(type);
        log.info("GET /feedback/type/{} - returned {} feedbacks", type, items.size());
        if (items.isEmpty()) {
            log.warn("No feedbacks found for type {}", type);
        }
        List<FeedbackResponse> result = items.stream()
                .map(f -> new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId(), f.getType())
                        .setStatusMessage("Feedback exists"))
                .toList();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/customer")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByCustomerName(@RequestParam String name) {
        List<Feedback> items = feedbackService.getFeedbackByCustomerName(name);
        log.info("GET /feedback/customer?name={} - returned {} feedbacks", name, items.size());
        if (items.isEmpty()) {
            log.warn("No feedbacks found for customer name {}", name);
        }
        List<FeedbackResponse> result = items.stream()
                .map(f -> new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId(), f.getType())
                        .setStatusMessage("Feedback exists"))
                .toList();
        return ResponseEntity.ok(result);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<FeedbackResponse> createFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody(required = false) FeedbackRequest req) {

        if (isBlank(customerId)) {
            log.warn("POST /feedback - missing X-Customer-Id header");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(null, null, null)
                            .setStatusMessage("X-Customer-Id header is required"));
        }
        if (findCustomerOrNull(customerId) == null) {
            log.warn("POST /feedback - customer {} does not exist", customerId);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(null, null, customerId)
                            .setStatusMessage("customer " + customerId + " does not exist"));
        }
        if (req == null || isBlank(req.comment)) {
            log.warn("POST /feedback - missing or blank comment for customer {}", customerId);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(null, null, customerId)
                            .setStatusMessage("comment is required"));
        }
        if (req.type == null) {
            log.warn("POST /feedback - missing feedback type for customer {}", customerId);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(null, req.comment, customerId)
                            .setStatusMessage("type is required"));
        }

        Feedback f = feedbackService.createFeedback(null, req.comment, customerId, req.type);
        log.info("POST /feedback - created feedback {} of type {} for customer {}", f.getId(), f.getType(), customerId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId(), f.getType())
                        .setStatusMessage("Created"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<FeedbackResponse> updateFeedback(@PathVariable String id, @RequestBody FeedbackRequest req) {
        if (req == null || isBlank(req.comment)) {
            log.warn("PUT /feedback/{} - missing or blank comment", id);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new FeedbackResponse(id, null, null)
                            .setStatusMessage("comment is required"));
        }

        Feedback existing = findFeedbackOrNull(id);
        if (existing == null) {
            log.warn("PUT /feedback/{} - feedback not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FeedbackResponse(id, null, null).setStatusMessage("Feedback " + id + " not found"));
        }

        Feedback f = feedbackService.updateFeedback(id, req.comment, req.type);
        log.info("PUT /feedback/{} - updated feedback", id);
        return ResponseEntity.ok(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId(), f.getType())
                .setStatusMessage("Updated"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        Feedback existing = findFeedbackOrNull(id);
        if (existing == null) {
            log.warn("DELETE /feedback/{} - feedback not found", id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback " + id + " not found");
        }

        feedbackService.deleteFeedback(id);
        log.info("DELETE /feedback/{} - deleted feedback", id);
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