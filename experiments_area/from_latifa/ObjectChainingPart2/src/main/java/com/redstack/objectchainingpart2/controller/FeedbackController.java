package com.redstack.objectchainingpart2.controller;

import com.redstack.objectchainingpart2.dto.FeedbackRequest;
import com.redstack.objectchainingpart2.dto.FeedbackResponse;
import com.redstack.objectchainingpart2.model.Feedback;
import com.redstack.objectchainingpart2.service.FeedbackService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    // Get all feedback
    @GetMapping
    public ResponseEntity<ArrayList<FeedbackResponse>> getAllFeedback() {

        ArrayList<FeedbackResponse> feedbackResponses = new ArrayList<>();

        for (Feedback feedback : feedbackService.getAllFeedback()) {

            FeedbackResponse response = new FeedbackResponse(
                    feedback.getId(),
                    feedback.getCustomerId()
            ).setMessage(feedback.getMessage());

            feedbackResponses.add(response);
        }

        return ResponseEntity.ok(feedbackResponses);
    }

    // Get feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {

            FeedbackResponse response = new FeedbackResponse(id, null)
                    .setMessage("Feedback not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getCustomerId()
        ).setMessage(feedback.getMessage());

        return ResponseEntity.ok(response);
    }

    // Add feedback
    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestBody FeedbackRequest feedbackRequest) {

        String id = String.valueOf(
                feedbackService.getAllFeedback().size() + 1
        );

        Feedback feedback = new Feedback(
                id,
                feedbackRequest.getMessage(),
                feedbackRequest.getCustomerId()
        );

        try {

            Feedback createdFeedback = feedbackService.addFeedback(feedback);

            FeedbackResponse response = new FeedbackResponse(
                    createdFeedback.getId(),
                    createdFeedback.getCustomerId()
            ).setMessage(createdFeedback.getMessage());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(response);

        } catch (IllegalArgumentException exception) {

            FeedbackResponse response = new FeedbackResponse(
                    id,
                    feedbackRequest.getCustomerId()
            ).setMessage(exception.getMessage());

            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(response);
        }
    }
}
