package com.example.empapi.controller;

import com.example.empapi.dto.FeedbackRequest;
import com.example.empapi.dto.FeedbackResponse;
import com.example.empapi.model.Feedback;
import com.example.empapi.service.CustomerService;
import com.example.empapi.service.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    private final FeedbackService feedbackService;
    private final CustomerService customerService;

    public FeedbackController(FeedbackService feedbackService, CustomerService customerService) {
        this.feedbackService = feedbackService;
        this.customerService = customerService;
    }

    @PostMapping
    public ResponseEntity<FeedbackResponse> addFeedback(@RequestBody FeedbackRequest request) {
        if (customerService.findById(request.customerId) == null) {
            FeedbackResponse notFound = new FeedbackResponse(null, request.customerId, null, 0)
                    .setMessage("Customer " + request.customerId + " not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }

        // request DTO -> model (by hand)
        Feedback feedback = new Feedback(request.customerId, request.text, request.rating);
        Feedback saved = feedbackService.create(feedback);

        // model -> response DTO (by hand), using the chained method
        FeedbackResponse response = new FeedbackResponse(
                saved.getId(), saved.getCustomerId(), saved.getText(), saved.getRating())
                .setMessage("Created");
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedback(@PathVariable String id) {
        Feedback feedback = feedbackService.findById(id);
        if (feedback == null) {
            FeedbackResponse notFound = new FeedbackResponse(id, null, null, 0)
                    .setMessage("Feedback " + id + " not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFound);
        }
        FeedbackResponse response = new FeedbackResponse(
                feedback.getId(), feedback.getCustomerId(), feedback.getText(), feedback.getRating())
                .setMessage("Feedback exists");
        return ResponseEntity.ok(response);
    }
}
