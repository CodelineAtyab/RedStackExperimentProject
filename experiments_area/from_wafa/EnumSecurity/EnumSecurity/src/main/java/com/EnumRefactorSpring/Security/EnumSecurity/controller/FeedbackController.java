package com.EnumRefactorSpring.Security.EnumSecurity.controller;

import com.EnumRefactorSpring.Security.EnumSecurity.dto.FeedbackRequest;
import com.EnumRefactorSpring.Security.EnumSecurity.dto.FeedbackResponse;
import com.EnumRefactorSpring.Security.EnumSecurity.service.FeedbackService;
import com.EnumRefactorSpring.Security.EnumSecurity.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerService customerService;

    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {

        return ResponseEntity.status(HttpStatus.OK)
                .body(feedbackService.getAllFeedback());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(
            @PathVariable String id) {

        FeedbackResponse response = feedbackService.getFeedback(id);

        if (response == null) {

            FeedbackResponse error = new FeedbackResponse(null, null)
                    .setFeedbackId(id)
                    .setStatus("feedback " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(error);
        }

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false)
            String customerId,
            @RequestBody(required = false) FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {

            FeedbackResponse response = new FeedbackResponse(null, null)
                    .setStatus("X-Customer-Id header is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        if (!customerService.customerExists(customerId)) {

            FeedbackResponse response =
                    new FeedbackResponse(customerId, null)
                            .setStatus("customer " + customerId
                                    + " does not exist");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        if (request == null || request.message == null
                || request.message.isBlank()) {

            FeedbackResponse response =
                    new FeedbackResponse(customerId, null)
                            .setStatus("message is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        if (request.type == null) {

            FeedbackResponse response =
                    new FeedbackResponse(customerId, request.message)
                            .setStatus("type is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.addFeedback(customerId, request));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable String id,
            @RequestBody(required = false) FeedbackRequest request) {

        if (!feedbackService.feedbackExists(id)) {

            FeedbackResponse response = new FeedbackResponse(null, null)
                    .setFeedbackId(id)
                    .setStatus("feedback " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        if (request == null || request.message == null
                || request.message.isBlank()) {

            FeedbackResponse response = new FeedbackResponse(null, null)
                    .setFeedbackId(id)
                    .setStatus("message is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        if (request.type == null) {

            FeedbackResponse response =
                    new FeedbackResponse(null, request.message)
                            .setFeedbackId(id)
                            .setStatus("type is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        return ResponseEntity.status(HttpStatus.OK)
                .body(feedbackService.updateFeedback(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<FeedbackResponse> deleteFeedback(
            @PathVariable String id) {

        if (!feedbackService.feedbackExists(id)) {

            FeedbackResponse response = new FeedbackResponse(null, null)
                    .setFeedbackId(id)
                    .setStatus("feedback " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        FeedbackResponse response = feedbackService.deleteFeedback(id)
                .setStatus("feedback " + id + " deleted");

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(response);
    }

    @DeleteMapping
    public ResponseEntity<FeedbackResponse> deleteAllFeedback() {

        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(feedbackService.deleteAllFeedback());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<FeedbackResponse> invalidRequestBody(
            HttpMessageNotReadableException exception) {

        FeedbackResponse response = new FeedbackResponse(null, null)
                .setStatus("Invalid request body or feedback type");

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(response);
    }
}