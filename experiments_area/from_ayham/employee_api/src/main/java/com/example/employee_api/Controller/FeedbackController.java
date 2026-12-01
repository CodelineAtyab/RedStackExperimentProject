package com.example.employee_api.Controller;

import java.util.List;

import com.example.employee_api.Exceptions.FeedbackNotFoundException;
import com.example.employee_api.Exceptions.InvalidFeedbackCustomerException;
import com.example.employee_api.Model.Feedback;
import com.example.employee_api.Service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {
    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping
    public ResponseEntity<List<Feedback>> getAllFeedbacks() {
        return ResponseEntity.status(HttpStatus.OK).body(feedbackService.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Feedback> getFeedbackById(@PathVariable String id) {
        return ResponseEntity.status(HttpStatus.OK).body(feedbackService.findById(id));
    }

    @PostMapping
    public ResponseEntity<?> createFeedback(@RequestBody(required = false) Feedback newFeedback) {
        if (newFeedback == null || newFeedback.message == null || newFeedback.message.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Feedback message is required.");
        }
        if (newFeedback.customerId == null || newFeedback.customerId.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Feedback customerId is required.");
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(feedbackService.create(newFeedback));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody(required = false) Feedback updatedFeedback) {
        feedbackService.findById(id);
        if (updatedFeedback == null || updatedFeedback.message == null || updatedFeedback.message.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Feedback message is required.");
        }
        if (updatedFeedback.customerId == null || updatedFeedback.customerId.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Feedback customerId is required.");
        }

        return ResponseEntity.status(HttpStatus.OK).body(feedbackService.update(id, updatedFeedback));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFeedback(@PathVariable String id) {
        feedbackService.delete(id);
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback with ID " + id + " has been deleted.");
    }

    @ExceptionHandler(FeedbackNotFoundException.class)
    public ResponseEntity<String> handleFeedbackNotFound(FeedbackNotFoundException exception) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(exception.getMessage());
    }

    @ExceptionHandler(InvalidFeedbackCustomerException.class)
    public ResponseEntity<String> handleInvalidFeedbackCustomer(InvalidFeedbackCustomerException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }
}
