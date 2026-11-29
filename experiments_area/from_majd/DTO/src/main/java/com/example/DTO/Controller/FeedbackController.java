package com.example.DTO.Controller;

import com.example.DTO.Feedback;
import com.example.DTO.FeedbackRequest;
import com.example.DTO.FeedbackResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.UUID;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    public ArrayList<Feedback> feedbackList = new ArrayList<>();

    @PostMapping()
    public ResponseEntity<FeedbackResponse> createFeedback(@RequestBody FeedbackRequest request) {
        Feedback feedback = new Feedback();
        feedback.id = UUID.randomUUID().toString();
        feedback.message = request.message;

        feedbackList.add(feedback);

        FeedbackResponse response = new FeedbackResponse()
                .setFeedbackId(feedback.id)
                .setMessage(feedback.message)
                .setStatusMessage("Created");

        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getFeedbackById(@PathVariable String id) {
        for (Feedback feedback : feedbackList) {
            if (feedback.id != null && feedback.id.equals(id)) {
                FeedbackResponse response = new FeedbackResponse()
                        .setFeedbackId(feedback.id)
                        .setMessage(feedback.message)
                        .setStatusMessage("Feedback found");

                return ResponseEntity.ok(response);
            }
        }

        FeedbackResponse notFound = new FeedbackResponse()
                .setStatusMessage("ID not found");

        return ResponseEntity.status(404).body(notFound);
    }


    @GetMapping()
    public ArrayList<Feedback> getAllFeedbacks()
    {

        return feedbackList;

    }
}