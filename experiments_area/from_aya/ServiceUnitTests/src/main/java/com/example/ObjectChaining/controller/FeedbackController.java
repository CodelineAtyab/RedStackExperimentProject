
package com.example.ObjectChaining.controller;

import com.example.ObjectChaining.dto.FeedbackRequest;
import com.example.ObjectChaining.dto.FeedbackResponse;
import com.example.ObjectChaining.model.Feedback;
import com.example.ObjectChaining.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    // POST
    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestBody FeedbackRequest request) {

        Feedback feedback = new Feedback(
                null,
                request.getMessage(),
                request.getCustomerId()
        );

        Feedback newFeedback = feedbackService.addFeedback(feedback);

        if (newFeedback == null) {
            FeedbackResponse response = new FeedbackResponse(
                    null,
                    request.getMessage(),
                    request.getCustomerId(),
                    "Customer not found"
            );

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        FeedbackResponse response = new FeedbackResponse(
                newFeedback.getId(),
                newFeedback.getMessage(),
                newFeedback.getCustomerId(),
                null
        ).setResponseMessage("Created");

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // GET all feedback
    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {

        List<Feedback> feedbackList = feedbackService.getAllFeedback();
        List<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbackList) {

            FeedbackResponse response = new FeedbackResponse(
                    feedback.getId(),
                    feedback.getMessage(),
                    feedback.getCustomerId(),
                    "Feedback exists"
            );

            responses.add(response);
        }

        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    // GET feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {
            FeedbackResponse response = new FeedbackResponse(
                    id,
                    null,
                    null,
                    "Feedback not found"
            );

            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        }

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId(),
                null
        ).setResponseMessage("Feedback exists");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // PUT
    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackRequest request) {

        Feedback updatedFeedback = new Feedback(
                id,
                request.getMessage(),
                request.getCustomerId()
        );

        Feedback feedback = feedbackService.updateFeedback(id, updatedFeedback);

        if (feedback == null) {

            if (feedbackService.getFeedbackById(id) == null) {
                FeedbackResponse response = new FeedbackResponse(
                        id, null, request.getCustomerId(), "Feedback not found"
                );

                return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
            }

            FeedbackResponse response = new FeedbackResponse(
                    id, request.getMessage(), request.getCustomerId(),
                    "Customer not found"
            );

            return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
        }

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId(),
                null
        ).setResponseMessage("Updated");

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {

        if (!feedbackService.deleteFeedback(id)) {
            return new ResponseEntity<>("Feedback not found",
                    HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>("Removed", HttpStatus.OK);
    }
}
