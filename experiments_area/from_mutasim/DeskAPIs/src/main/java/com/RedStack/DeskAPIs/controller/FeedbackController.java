package com.RedStack.DeskAPIs.controller;

import com.RedStack.DeskAPIs.dto.FeedbackRequest;
import com.RedStack.DeskAPIs.dto.FeedbackResponse;
import com.RedStack.DeskAPIs.model.Feedback;
import com.RedStack.DeskAPIs.service.CustomerService;
import com.RedStack.DeskAPIs.service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;
import com.RedStack.DeskAPIs.enums.FeedbackType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.Arrays;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {
    private final CustomerService customerService;
    private final FeedbackService feedbackService;

    public FeedbackController(CustomerService customerService, FeedbackService feedbackService) {
        this.customerService = customerService;
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> registerFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String headerCustomerId,
            @RequestBody(required = false) FeedbackRequest request) {

        if (headerCustomerId == null || headerCustomerId.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("X-Customer-Id header is required")
                            .setMessageType("Error"));
        }
        if (request == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Request body is required")
                            .setMessageType("Error"));
        }
        if (request.comment == null || request.comment.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Comment is required")
                            .setMessageType("Error"));
        }
        if (request.type == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Feedback type is required")
                            .setMessageType("Error"));
        }
        if (!customerService.customerExists(headerCustomerId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Customer " + headerCustomerId + " does not exist")
                            .setMessageType("Error"));
        }
        Feedback feedback = feedbackService.registerFeedback(
                headerCustomerId, request.comment, request.type);

        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Customer " + headerCustomerId + " does not exist")
                            .setMessageType("Error"));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(
                new FeedbackResponse(feedback.id, feedback.customerId, feedback.comment, feedback.type)
                        .setMessage("Feedback created")
                        .setMessageType("Success"));
    }

    @GetMapping
    public ResponseEntity<ArrayList<FeedbackResponse>> getAllFeedbacks() {
        ArrayList<FeedbackResponse> responses = new ArrayList<>();
        for (Feedback feedback : feedbackService.getAllFeedbacks()) {
            responses.add(new FeedbackResponse(feedback.id, feedback.customerId, feedback.comment, feedback.type)
                    .setMessage("Feedback exists")
                    .setMessageType("Info"));
        }
        return ResponseEntity.status(HttpStatus.OK).body(responses);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getSpecificFeedback(
            @PathVariable("id") String id) {
        Feedback feedback = feedbackService.getSpecificFeedback(id);
        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new FeedbackResponse(id, null, null, null)
                            .setMessage("Feedback " + id + " not found")
                            .setMessageType("Error"));
        }
        return ResponseEntity.status(HttpStatus.OK).body(
                new FeedbackResponse(feedback.id, feedback.customerId, feedback.comment, feedback.type)
                        .setMessage("Feedback exists")
                        .setMessageType("Info"));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable("id") String id,
            @RequestBody(required = false) FeedbackRequest.UpdateRequest request) {
        if (request == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Request body is required")
                            .setMessageType("Error"));
        }
        if (request.comment == null || request.comment.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Comment is required")
                            .setMessageType("Error"));
        }
        if (request.type == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Feedback type is required")
                            .setMessageType("Error"));
        }
        if (request.customerId != null && request.customerId.isBlank()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Customer ID is required")
                            .setMessageType("Error"));
        }
        if (request.customerId != null && !customerService.customerExists(request.customerId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Customer " + request.customerId + " does not exist")
                            .setMessageType("Error"));
        }
        Feedback feedback = feedbackService.getSpecificFeedback(id);
        if (feedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new FeedbackResponse(id, null, null, null)
                            .setMessage("Feedback " + id + " not found")
                            .setMessageType("Error"));
        }
        String customerId = feedback.customerId;
        if (request.customerId != null) {
            customerId = request.customerId;
        }
        if (!customerService.customerExists(customerId)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new FeedbackResponse(null, null, null, null)
                            .setMessage("Customer " + customerId + " does not exist")
                            .setMessageType("Error"));
        }
        Feedback updatedFeedback = feedbackService.updateFeedback(
                id, customerId, request.comment, request.type);
        if (updatedFeedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new FeedbackResponse(id, null, null, null)
                            .setMessage("Feedback " + id + " not found")
                            .setMessageType("Error"));
        }
        return ResponseEntity.status(HttpStatus.OK).body(
                new FeedbackResponse(updatedFeedback.id, updatedFeedback.customerId, updatedFeedback.comment, updatedFeedback.type)
                        .setMessage("Feedback updated")
                        .setMessageType("Success"));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<FeedbackResponse> deleteFeedback(
            @PathVariable("id") String id) {
        if (feedbackService.getSpecificFeedback(id) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new FeedbackResponse(id, null, null, null)
                            .setMessage("Feedback " + id + " not found")
                            .setMessageType("Error"));
        }
        if (!feedbackService.deleteFeedback(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
                    new FeedbackResponse(id, null, null, null)
                            .setMessage("Feedback " + id + " not found")
                            .setMessageType("Error"));
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(
                new FeedbackResponse(id, null, null, null)
                        .setMessage("Feedback " + id + " deleted")
                        .setMessageType("Success"));
    }

    @DeleteMapping
    public ResponseEntity<FeedbackResponse> deleteAllFeedbacks() {
        feedbackService.deleteAllFeedbacks();
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(
                new FeedbackResponse(null, null, null, null)
                        .setMessage("All feedbacks deleted")
                        .setMessageType("Success"));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<FeedbackResponse> invalidFeedbackBody() {
        String allowedTypes = Arrays.toString(FeedbackType.values());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                new FeedbackResponse(null, null, null, null)
                        .setMessage("Invalid feedback request. Check the JSON and use one of these types: " + allowedTypes)
                        .setMessageType("Error"));
    }

}
