package com.RedStack.DeskAPIs.controller;

import com.RedStack.DeskAPIs.dto.FeedbackRequest;
import com.RedStack.DeskAPIs.dto.FeedbackResponse;
import com.RedStack.DeskAPIs.model.Feedback;
import com.RedStack.DeskAPIs.service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {
    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> registerFeedback(
            @RequestBody FeedbackRequest request) {

        Feedback feedback = feedbackService.registerFeedback(
                request.customerId,
                request.comment
        );

        if (feedback == null) {
            FeedbackResponse response = new FeedbackResponse(
                    null,
                    request.customerId,
                    null
            ).setMessage("Customer not found")
                    .setMessageType("Error");

            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        FeedbackResponse response = new FeedbackResponse(
                feedback.id,
                feedback.customerId,
                feedback.comment
        ).setMessage("Feedback Created")
                .setMessageType("Success");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getSpecificFeedback(
            @PathVariable("id") String id) {

        Feedback feedback = feedbackService.getSpecificFeedback(id);

        if (feedback != null) {
            FeedbackResponse response = new FeedbackResponse(
                    feedback.id,
                    feedback.customerId,
                    feedback.comment
            ).setMessage("Feedback exists")
                    .setMessageType("Info");

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(response);
        }

        FeedbackResponse response = new FeedbackResponse(
                id,
                null,
                null
        ).setMessage("Feedback not found")
                .setMessageType("Error");

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<ArrayList<FeedbackResponse>> getAllFeedbacks() {
        ArrayList<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbackService.getAllFeedbacks()) {

            FeedbackResponse response = new FeedbackResponse(
                    feedback.id,
                    feedback.customerId,
                    feedback.comment
            ).setMessage("Feedback exists")
                    .setMessageType("Info");
            responses.add(response);
        }
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responses);
    }
}