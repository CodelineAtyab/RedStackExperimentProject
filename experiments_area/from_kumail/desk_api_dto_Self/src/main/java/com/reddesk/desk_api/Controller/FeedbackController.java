package com.reddesk.desk_api.Controller;

import com.reddesk.desk_api.dto.FeedbackRequest;
import com.reddesk.desk_api.dto.FeedbackResponse;
import com.reddesk.desk_api.enums.FeedbackType;
import com.reddesk.desk_api.model.Feedback;
import com.reddesk.desk_api.service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping(path = {"/feedback", "/feedbacks"})
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {
        List<FeedbackResponse> responses = feedbackService.getAllFeedback().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping(path = "/type/{type}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByType(@PathVariable FeedbackType type) {
        List<FeedbackResponse> responses = feedbackService.getFeedbackByType(type).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping(path = "/customer")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByCustomerName(@RequestParam String name) {
        List<FeedbackResponse> responses = feedbackService.getFeedbackByCustomerName(name).stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping(path = "/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MAINTAINER')")
    public ResponseEntity<FeedbackResponse> getSpecificFeedback(@PathVariable String id) {
        Optional<Feedback> feedbackOpt = feedbackService.getFeedbackById(id);
        if (feedbackOpt.isPresent()) {
            return ResponseEntity.ok(toResponse(feedbackOpt.get()));
        }

        FeedbackResponse response = new FeedbackResponse(
                "Feedback not found",
                null,
                "error"
        ).setFeedbackId(id);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CUSTOMER')")
    public ResponseEntity<FeedbackResponse> registerFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody(required = false) FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            FeedbackResponse response = new FeedbackResponse(
                    "X-Customer-Id header is required",
                    null,
                    "error"
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (request == null || request.message == null || request.message.isBlank()) {
            FeedbackResponse response = new FeedbackResponse(
                    "Feedback message is required",
                    customerId,
                    "error"
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (request.type == null) {
            FeedbackResponse response = new FeedbackResponse(
                    "Feedback type is required (PRAISE, COMPLAIN, SUGGESTION)",
                    customerId,
                    "error"
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Optional<Feedback> createdOpt = feedbackService.createFeedback(customerId, request.message, request.type);
        if (createdOpt.isEmpty()) {
            FeedbackResponse response = new FeedbackResponse(
                    "Customer " + customerId + " does not exist",
                    customerId,
                    "error"
            );
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(createdOpt.get()));
    }

    @PutMapping(path = "/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable String id,
            @RequestBody(required = false) FeedbackRequest request) {

        if (request == null || request.message == null || request.message.isBlank()) {
            FeedbackResponse response = new FeedbackResponse(
                    "Feedback message is required",
                    null,
                    "error"
            ).setFeedbackId(id);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Optional<Feedback> updatedOpt = feedbackService.updateFeedback(id, request.message, request.type);
        if (updatedOpt.isEmpty()) {
            FeedbackResponse response = new FeedbackResponse(
                    "Feedback " + id + " not found",
                    null,
                    "error"
            ).setFeedbackId(id);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        return ResponseEntity.ok(toResponse(updatedOpt.get()));
    }

    @DeleteMapping(path = "/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {
        if (!feedbackService.deleteFeedback(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "Feedback " + id + " not found"));
        }

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(Map.of("message", "Feedback " + id + " deleted"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<FeedbackResponse> handleInvalidJson(HttpMessageNotReadableException ex) {
        FeedbackResponse response = new FeedbackResponse(
                "Invalid request body or feedback type. Allowed types: PRAISE, COMPLAIN, SUGGESTION",
                null,
                "error"
        );
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    private FeedbackResponse toResponse(Feedback feedback) {
        String customerId = feedback.customer != null ? feedback.customer.id : null;
        return new FeedbackResponse(feedback.message, customerId, "success")
                .setFeedbackId(feedback.id)
                .setType(feedback.type);
    }
}
