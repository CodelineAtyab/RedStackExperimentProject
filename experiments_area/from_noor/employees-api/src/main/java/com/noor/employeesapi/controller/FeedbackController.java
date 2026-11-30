
package com.noor.employeesapi.controller;

import com.noor.employeesapi.dto.FeedbackRequest;
import com.noor.employeesapi.dto.FeedbackResponse;
import com.noor.employeesapi.model.Feedback;
import com.noor.employeesapi.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    private FeedbackResponse toResponse(Feedback feedback) {
        return new FeedbackResponse()
                .setId(feedback.getId())
                .setCustomerId(feedback.getCustomerId())
                .setMessage(feedback.getMessage())
                .setRating(feedback.getRating());
    }

    @GetMapping
    public List<FeedbackResponse> getAllFeedback() {
        return feedbackService.getAllFeedback()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(feedback));
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestBody FeedbackRequest request) {

        Feedback feedback = new Feedback(
                UUID.randomUUID().toString(),
                request.getCustomerId(),
                request.getMessage(),
                request.getRating()
        );

        Feedback savedFeedback = feedbackService.addFeedback(feedback);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(toResponse(savedFeedback));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackRequest request) {

        Feedback updated = new Feedback(
                id,
                request.getCustomerId(),
                request.getMessage(),
                request.getRating()
        );

        Feedback feedback = feedbackService.updateFeedback(id, updated);

        if (feedback == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(toResponse(feedback));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFeedback(@PathVariable String id) {

        if (feedbackService.deleteFeedback(id)) {
            return ResponseEntity.noContent().build();
        }

        return ResponseEntity.notFound().build();
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByCustomer(
            @PathVariable String customerId) {

        List<FeedbackResponse> responses =
                feedbackService.getFeedbackByCustomer(customerId)
                        .stream()
                        .map(this::toResponse)
                        .toList();

        return ResponseEntity.ok(responses);
    }
}
