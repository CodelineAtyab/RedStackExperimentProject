package com.SpringCustomer.feedback.controllers;

import com.SpringCustomer.feedback.dto.FeedbackRequest;
import com.SpringCustomer.feedback.dto.FeedbackResponse;
import com.SpringCustomer.feedback.models.Feedback;
import com.SpringCustomer.feedback.services.FeedbackService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping(path = "/feedbacks")
public class FeedbackController {

    @Autowired
    FeedbackService feedbackService;

    // GET - Get all feedback
    @GetMapping
    public ArrayList<Feedback> getAllFeedback() {
        return feedbackService.getAllFeedback();
    }

    // GET - Get specific feedback by ID
    @GetMapping(path = "/{id}")
    public ResponseEntity<FeedbackResponse> getSpecificFeedback(@PathVariable String id) {
        Feedback fetchedFeedback = feedbackService.getSpecificFeedback(id);
        if (fetchedFeedback == null) {
            FeedbackResponse response = new FeedbackResponse(id, null, null, null).setStatusMessage("Feedback not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        // Convert model to response DTO using object chaining
        FeedbackResponse response = new FeedbackResponse(
                fetchedFeedback.getId(),
                fetchedFeedback.getName(),
                fetchedFeedback.getMessage(),
                null
        ).setStatusMessage("Feedback exists");
        return ResponseEntity.status(HttpStatus.OK).body(response);

    }

    // POST - Register new feedback
    @PostMapping
    public ResponseEntity<FeedbackResponse> registerFeedback(@RequestBody FeedbackRequest request) {
        // Convert request DTO to model
        Feedback feedback = new Feedback(null, request.getName(), request.getMessage());
        Feedback registeredFeedback = feedbackService.registerFeedback(feedback);// Register feedback using the service
        // Convert model to response DTO using object chaining
        FeedbackResponse response = new FeedbackResponse(
                registeredFeedback.getId(),
                registeredFeedback.getName(),
                registeredFeedback.getMessage(),
                null
        ).setStatusMessage("Created");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // PATCH - Update existing feedback
    @PatchMapping(path = "/{id}")
    public ResponseEntity<Feedback> updateExistingFeedback(@PathVariable String id, @RequestBody Feedback incomingFeedbackObj) {
        Feedback updatedFeedback = feedbackService.updateExistingFeedback(id, incomingFeedbackObj);
        if (updatedFeedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.status(HttpStatus.OK).body(updatedFeedback);
    }

    // DELETE - Delete specific feedback
    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Boolean> deleteSpecific(@PathVariable String id) {
        Boolean deleted = feedbackService.deleteSpecific(id);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(false);
        }
        return ResponseEntity.status(HttpStatus.OK).body(true);
    }

    // DELETE - Delete all feedback
    @DeleteMapping
    public Boolean deleteAll() {
        return feedbackService.deleteAll();
    }
}