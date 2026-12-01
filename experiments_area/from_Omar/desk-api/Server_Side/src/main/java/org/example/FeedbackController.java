package org.example;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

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
    public List<FeedbackResponse> getAllFeedback() {
        List<FeedbackResponse> result = new ArrayList<>();
        for (Feedback f : feedbackService.getAllFeedbacks()) {
            result.add(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId()).setStatusMessage("Feedback exists"));
        }
        return result;
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable String id) {
        try {
            Feedback f = feedbackService.getFeedbackById(id);
            return ResponseEntity.ok(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId()).setStatusMessage("Feedback exists"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FeedbackResponse(id, null, null).setStatusMessage("Feedback with ID " + id + " not found."));
        }
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> createFeedback(@RequestBody FeedbackRequest req) {
        try {
            customerService.getCustomerById(req.customerId);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FeedbackResponse(req.id, req.message, req.customerId)
                            .setStatusMessage("Customer ID '" + req.customerId + "' does not exist."));
        }

        Feedback f = feedbackService.createFeedback(req.id, req.message, req.customerId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId()).setStatusMessage("Created"));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(@PathVariable String id, @RequestBody FeedbackRequest req) {
        try {
            customerService.getCustomerById(req.customerId);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FeedbackResponse(id, req.message, req.customerId)
                            .setStatusMessage("Associated Customer ID '" + req.customerId + "' does not exist."));
        }

        try {
            Feedback f = feedbackService.updateFeedback(id, req.message);
            return ResponseEntity.ok(new FeedbackResponse(f.getId(), f.getMessage(), f.getCustomerId()).setStatusMessage("Updated"));
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new FeedbackResponse(id, null, null).setStatusMessage("Feedback with ID " + id + " not found."));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        try {
            feedbackService.deleteFeedback(id);
            return ResponseEntity.ok("Successfully deleted feedback with ID: " + id);
        } catch (NoSuchElementException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback with ID " + id + " not found.");
        }
    }
}