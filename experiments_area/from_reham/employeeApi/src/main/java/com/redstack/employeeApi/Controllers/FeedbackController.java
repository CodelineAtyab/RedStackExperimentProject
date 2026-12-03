package com.redstack.employeeApi.Controllers;


import com.redstack.employeeApi.Feedback;
import com.redstack.employeeApi.services.FeedbackService;
import com.redstack.employeeApi.dto.FeedbackRequest;
import com.redstack.employeeApi.dto.FeedbackResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.ArrayList;

import java.util.List;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    //GET ALL FEEDBACK
    @GetMapping
    public ResponseEntity<?> getFeedbacks() {
        List<Feedback> feedbacks = feedbackService.getFeedbacks();
        List<FeedbackResponse> responses = new ArrayList<>();
        for (Feedback feedback : feedbacks) {
            FeedbackResponse response = new FeedbackResponse(
                    feedback.getId(),
                    feedback.getComment(),
                    feedback.getCustomerId(),
                    feedback.getType(),
                    "Feedback found"
            );
            responses.add(response);
        }
        return ResponseEntity.ok(responses);
    }

    //GET ONE FEEDBACK
    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedbackById(@PathVariable String id) {
        Feedback feedback = feedbackService.getFeedbackById(id);
        //If feedback do not exist
        if (feedback == null) {
            FeedbackResponse response = new FeedbackResponse(
                    id,null,null,null,"Feedback not found"
            );
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
        //Feedback Exist
        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getComment(),
                feedback.getCustomerId(),
                feedback.getType(),
                "Feedback found"
        );

        return ResponseEntity.ok(response);
    }

    // POST - Add feedback
    @PostMapping
    public ResponseEntity<?> addFeedback(
            @RequestHeader(value = "X-Customer-Id", required = false) String customerId,
            @RequestBody FeedbackRequest request) {

        if (customerId == null || customerId.isBlank()) {
            return ResponseEntity.badRequest()
                    .body("X-Customer-Id header is required");
        }
        if (request.getComment() == null || request.getComment().isBlank()) {
            return ResponseEntity.badRequest()
                    .body("Feedback comment is required");
        }
        if (request.getType() == null) {
            return ResponseEntity.badRequest()
                    .body("Feedback type is required");
        }
        Feedback feedback = new Feedback(
                null,
                request.getComment(),
                request.getType(),
                customerId
        );
        boolean added = feedbackService.addFeedback(feedback);
        if (!added) {
            return ResponseEntity.badRequest()
                    .body("customer " + customerId + " does not exist");
        }
        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getComment(),
                feedback.getCustomerId(),
                feedback.getType(),
                "Feedback created successfully"
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    // PUT - Update feedback
    @PutMapping("/{id}")
    public ResponseEntity<?> updateFeedback(
            @PathVariable String id,
            @RequestBody FeedbackRequest request) {
        if (request.getComment() == null || request.getComment().isBlank()) {
            return ResponseEntity.badRequest().body("Feedback comment is required");
        }
        if (request.getType() == null) {
            return ResponseEntity.badRequest().body("Feedback type is required");
        }
        Feedback existingFeedback = feedbackService.getFeedbackById(id);
        if (existingFeedback == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback not found");
        }
        Feedback updatedFeedback = new Feedback(
                null,
                request.getComment(),
                request.getType(),
                existingFeedback.getCustomerId()
        );
        boolean updated = feedbackService.updateFeedback(id, updatedFeedback);
        if (!updated) {
            return ResponseEntity.badRequest().body("Feedback could not be updated");
        }
        Feedback feedback = feedbackService.getFeedbackById(id);
        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(),
                feedback.getComment(),
                feedback.getCustomerId(),
                feedback.getType(),
                "Feedback updated successfully"
        );
        return ResponseEntity.ok(response);
    }

    //DELETE a feedback BY ID
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFeedback(@PathVariable String id) {
        boolean deleted = feedbackService.deleteFeedback(id);

        if (!deleted) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Feedback with id " + id + " not found");
        }
        return ResponseEntity.status(HttpStatus.ACCEPTED).body("Feedback deleted");
    }

}