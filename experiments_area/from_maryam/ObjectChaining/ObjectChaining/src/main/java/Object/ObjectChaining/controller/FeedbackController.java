package Object.ObjectChaining.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;

import Object.ObjectChaining.model.Feedback;
import Object.ObjectChaining.service.FeedbackService;
import Object.ObjectChaining.dto.FeedbackRequest;
import Object.ObjectChaining.dto.FeedbackResponse;

import java.util.List;
import java.util.ArrayList;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<?> addFeedback(
            @RequestBody FeedbackRequest request) {

        Feedback feedback = new Feedback(
                null,
                request.getMessage(),
                request.getCustomerId()
        );

        Feedback newFeedback = feedbackService.addFeedback(feedback);

        if (newFeedback == null) {
            return ResponseEntity.status(404).body("Customer not found");
        }

        FeedbackResponse response = new FeedbackResponse(
                newFeedback.getId(),
                newFeedback.getMessage(),
                newFeedback.getCustomerId()
        ).setFeedbackId(newFeedback.getId());

        return ResponseEntity.status(201).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {

        List<FeedbackResponse> responseList = new ArrayList<>();

        for (Feedback feedback : feedbackService.getAllFeedback()) {

            FeedbackResponse response = new FeedbackResponse(
                    feedback.getId(),
                    feedback.getMessage(),
                    feedback.getCustomerId()
            );

            responseList.add(response);
        }

        return ResponseEntity.ok(responseList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getFeedback(@PathVariable String id) {

        Feedback foundFeedback = feedbackService.getFeedback(id);

        if (foundFeedback == null) {
            return ResponseEntity.status(404).body("Feedback not found");
        }

        FeedbackResponse response = new FeedbackResponse(
                foundFeedback.getId(),
                foundFeedback.getMessage(),
                foundFeedback.getCustomerId()
        );

        return ResponseEntity.ok(response);
    }
}