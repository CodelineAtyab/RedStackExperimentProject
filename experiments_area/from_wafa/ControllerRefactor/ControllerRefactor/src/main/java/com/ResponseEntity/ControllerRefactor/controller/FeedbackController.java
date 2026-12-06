package com.ResponseEntity.ControllerRefactor.controller;

import com.ResponseEntity.ControllerRefactor.dto.FeedbackRequest;
import com.ResponseEntity.ControllerRefactor.dto.FeedbackResponse;
import com.ResponseEntity.ControllerRefactor.service.FeedbackService;
import com.ResponseEntity.ControllerRefactor.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
            @RequestBody(required = false) FeedbackRequest request) {

        if (request == null || request.message == null
                || request.message.isBlank()) {

            FeedbackResponse response = new FeedbackResponse(null, null)
                    .setStatus("comment is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        if (request.customerId == null || request.customerId.isBlank()) {

            FeedbackResponse response =
                    new FeedbackResponse(null, request.message)
                            .setStatus("customerId is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        if (request.type == null) {

            FeedbackResponse response =
                    new FeedbackResponse(request.customerId, request.message)
                            .setStatus("type is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        if (!customerService.customerExists(request.customerId)) {

            FeedbackResponse response =
                    new FeedbackResponse(request.customerId, request.message)
                            .setStatus("customer " + request.customerId
                                    + " does not exist");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedbackService.addFeedback(request));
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
                    .setStatus("comment is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        if (request.type == null) {

            FeedbackResponse response =
                    new FeedbackResponse(request.customerId, request.message)
                            .setFeedbackId(id)
                            .setStatus("type is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(response);
        }

        if (request.customerId != null) {

            if (request.customerId.isBlank()) {

                FeedbackResponse response =
                        new FeedbackResponse(null, request.message)
                                .setFeedbackId(id)
                                .setStatus("belongsToId is required");

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }

            if (!customerService.customerExists(request.customerId)) {

                FeedbackResponse response =
                        new FeedbackResponse(request.customerId, request.message)
                                .setFeedbackId(id)
                                .setStatus("customer " + request.customerId
                                        + " does not exist");

                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(response);
            }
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
}