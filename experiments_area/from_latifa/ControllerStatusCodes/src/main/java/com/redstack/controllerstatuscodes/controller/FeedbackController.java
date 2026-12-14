package com.redstack.controllerstatuscodes.controller;

import com.redstack.controllerstatuscodes.dto.FeedbackRequest;
import com.redstack.controllerstatuscodes.dto.FeedbackResponse;
import com.redstack.controllerstatuscodes.model.Feedback;
import com.redstack.controllerstatuscodes.service.CustomerService;
import com.redstack.controllerstatuscodes.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.UUID;

@RestController
@RequestMapping(path = "/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private CustomerService customerService;

    // Get all feedback
    @GetMapping
    public ResponseEntity<ArrayList<FeedbackResponse>> getAllFeedback() {

        ArrayList<FeedbackResponse> feedbackResponses = new ArrayList<>();

        for (Feedback feedback : feedbackService.getAllFeedback()) {

            FeedbackResponse response = new FeedbackResponse(
                    feedback.getId(),
                    feedback.getComment(),
                    feedback.getType(),
                    feedback.getBelongsToId()
            );

            feedbackResponses.add(response);
        }

        return ResponseEntity.status(HttpStatus.OK).body(feedbackResponses);
    }

    // Get feedback by ID
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage("Feedback " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getComment(),
                feedback.getType(),
                feedback.getBelongsToId()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Add feedback
    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(
            @RequestBody(required = false) FeedbackRequest feedbackRequest) {

        if (feedbackRequest == null ||
                feedbackRequest.getComment() == null ||
                feedbackRequest.getComment().trim().isEmpty()) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage("Comment is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (feedbackRequest.getType() == null) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage("Type is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (feedbackRequest.getBelongsToId() == null ||
                feedbackRequest.getBelongsToId().trim().isEmpty()) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage("belongsToId is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (customerService.getCustomerById(feedbackRequest.getBelongsToId()) == null) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage(
                    "Customer " + feedbackRequest.getBelongsToId() + " does not exist"
            );

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        String id = UUID.randomUUID().toString();

        Feedback feedback = new Feedback(
                id,
                feedbackRequest.getComment(),
                feedbackRequest.getType(),
                feedbackRequest.getBelongsToId()
        );

        feedbackService.addFeedback(feedback);

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getComment(),
                feedback.getType(),
                feedback.getBelongsToId()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update feedback
    @PutMapping("/{id}")
    public ResponseEntity<FeedbackResponse> updateFeedback(
            @PathVariable String id,
            @RequestBody(required = false) FeedbackRequest feedbackRequest) {

        if (feedbackRequest == null ||
                feedbackRequest.getComment() == null ||
                feedbackRequest.getComment().trim().isEmpty()) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage("Comment is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (feedbackRequest.getType() == null) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage("Type is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (feedbackRequest.getBelongsToId() == null ||
                feedbackRequest.getBelongsToId().trim().isEmpty()) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage("belongsToId is required");

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        if (customerService.getCustomerById(feedbackRequest.getBelongsToId()) == null) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage(
                    "Customer " + feedbackRequest.getBelongsToId() + " does not exist"
            );

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        Feedback existingFeedback = feedbackService.getFeedbackById(id);

        if (existingFeedback == null) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage("Feedback " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        Feedback feedback = feedbackService.updateFeedback(
                id,
                feedbackRequest.getComment(),
                feedbackRequest.getType(),
                feedbackRequest.getBelongsToId()
        );

        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getComment(),
                feedback.getType(),
                feedback.getBelongsToId()
        );

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    // Delete feedback by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<FeedbackResponse> deleteFeedback(
            @PathVariable String id) {

        Feedback feedback = feedbackService.getFeedbackById(id);

        if (feedback == null) {

            FeedbackResponse response = new FeedbackResponse();
            response.setMessage("Feedback " + id + " not found");

            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

        feedbackService.deleteFeedback(id);

        FeedbackResponse response = new FeedbackResponse();
        response.setMessage("Feedback " + id + " deleted");

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    // Delete all feedback
    @DeleteMapping
    public ResponseEntity<FeedbackResponse> deleteAllFeedback() {

        feedbackService.deleteAllFeedback();

        FeedbackResponse response = new FeedbackResponse();
        response.setMessage("All feedback deleted");

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }
}