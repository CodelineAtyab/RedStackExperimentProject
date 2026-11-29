package com.example.DTOPractice.controller;

import com.example.DTOPractice.dto.FeedbackRequest;
import com.example.DTOPractice.dto.FeedbackResponse;
import com.example.DTOPractice.model.Feedback;
import com.example.DTOPractice.service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;

    public FeedbackController(FeedbackService feedbackService) {
        this.feedbackService = feedbackService;
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(@RequestBody FeedbackRequest request) {
        Feedback saved = feedbackService.create(request.customerId, request.text);

        FeedbackResponse response = new FeedbackResponse(saved.getId(), saved.getCustomerId(), saved.getText())
                .setMessage("Feedback received");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(@PathVariable String id) {
        Feedback feedback = feedbackService.findById(id);

        if (feedback == null) {
            FeedbackResponse notFound = new FeedbackResponse(id, null, null)
                    .setMessage("Feedback not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }

        FeedbackResponse response = new FeedbackResponse(feedback.getId(), feedback.getCustomerId(), feedback.getText())
                .setMessage("Feedback exists");
        return ResponseEntity.ok(response);
    }
}