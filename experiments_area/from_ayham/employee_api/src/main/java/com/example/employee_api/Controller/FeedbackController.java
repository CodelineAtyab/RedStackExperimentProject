package com.example.employee_api.Controller;

import java.util.ArrayList;
import java.util.List;

import com.example.employee_api.Exceptions.FeedbackNotFoundException;
import com.example.employee_api.Exceptions.InvalidFeedbackCustomerException;
import com.example.employee_api.Model.Feedback;
import com.example.employee_api.Service.FeedbackService;
import com.example.employee_api.dto.FeedbackRequest;
import com.example.employee_api.dto.FeedbackResponse;
import com.example.employee_api.dto.FeedbackUpdateRequest;
import com.example.employee_api.enums.FeedbackType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/feedback", "/feedbacks"})
public class FeedbackController {
    private static final Logger log = LoggerFactory.getLogger(FeedbackController.class);

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedbacks() {
        return ResponseEntity.status(HttpStatus.OK).body(toResponses(feedbackService.getAll()));
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByType(@PathVariable FeedbackType type) {
        List<Feedback> feedbacks = feedbackService.findByType(type);
        log.info("Found {} feedbacks of type {}", feedbacks.size(), type);
        if (feedbacks.isEmpty()) {
            log.warn("No feedback found for type {}", type);
        }
        return ResponseEntity.status(HttpStatus.OK).body(toResponses(feedbacks));
    }

    @GetMapping("/customer")
    public ResponseEntity<List<FeedbackResponse>> getFeedbackByCustomerName(@RequestParam String name) {
        List<Feedback> feedbacks = feedbackService.findByCustomerName(name);
        if (feedbacks.isEmpty()) {
            log.warn("No feedback found for customer name {}", name);
        }
        return ResponseEntity.status(HttpStatus.OK).body(toResponses(feedbacks));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable String id) {
        Feedback feedback = feedbackService.findById(id);
        return ResponseEntity.status(HttpStatus.OK).body(toResponse(feedback));
    }

    @PostMapping
    public ResponseEntity<?> createFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody(required = false) FeedbackRequest request) {
        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("X-Customer-Id header is required");
        }
        if (request == null || request.comment == null || request.comment.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("comment is required");
        }
        if (request.type == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("type is required");
        }

        Feedback newFeedback = new Feedback();
        newFeedback.message = request.comment;
        newFeedback.type = request.type;
        Feedback createdFeedback = feedbackService.create(newFeedback, customerId);
        log.info("Created feedback with id {}", createdFeedback.id);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(createdFeedback));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody(required = false) FeedbackUpdateRequest request) {
        feedbackService.findById(id);
        if (request == null || request.message == null || request.message.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("comment is required");
        }
        if (request.type == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("type is required");
        }
        if (request.customerId == null || request.customerId.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("customerId is required");
        }

        Feedback updatedFeedback = new Feedback();
        updatedFeedback.message = request.message;
        updatedFeedback.type = request.type;
        Feedback feedback = feedbackService.update(id, updatedFeedback, request.customerId);
        log.info("Updated feedback with id {}", feedback.id);
        return ResponseEntity.status(HttpStatus.OK).body(toResponse(feedback));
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
        log.warn("Could not save feedback: {}", exception.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(exception.getMessage());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<String> handleUnreadableFeedbackBody(HttpMessageNotReadableException exception) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid feedback body. type must be PRAISE, COMPLAIN, or SUGGESTION.");
    }

    private FeedbackResponse toResponse(Feedback feedback) {
        return new FeedbackResponse(feedback.id, feedback.message, feedback.type, feedback.customer.id);
    }

    private List<FeedbackResponse> toResponses(List<Feedback> feedbacks) {
        List<FeedbackResponse> responses = new ArrayList<>();
        for (Feedback feedback : feedbacks) {
            responses.add(toResponse(feedback));
        }
        return responses;
    }
}
