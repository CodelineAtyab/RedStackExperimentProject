package com.RedStack.DeskAPIs.controller;

import com.RedStack.DeskAPIs.dto.FeedbackRequest;
import com.RedStack.DeskAPIs.dto.FeedbackResponse;
import com.RedStack.DeskAPIs.model.Feedback;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;

@RestController
@RequestMapping("/feedbacks")
public class FeedbackController {
    private final ArrayList<Feedback> feedbackList =  new ArrayList<>();

    @RequestMapping
    public ResponseEntity<FeedbackResponse> registerFeedback(@RequestBody FeedbackRequest request) {

        String id = "f" + (feedbackList.size() +1);

        Feedback feedback = new Feedback(
                id,
                request.customerId,
                request.comment
        );

        feedbackList.add(feedback);

        FeedbackResponse response = new FeedbackResponse(
                feedback.id,
                feedback.customerId,
                feedback.comment
        ).setMessage("Feedback Created").setMessageType("Success");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/{id}")
    public ResponseEntity<FeedbackResponse> getSpecificFeedback(
            @PathVariable("id") String id) {

        for (Feedback feedback : feedbackList) {

            if (feedback.id.equals(id)) {

                FeedbackResponse response = new FeedbackResponse(
                        feedback.id,
                        feedback.customerId,
                        feedback.comment
                ).setMessage("Feedback exists").setMessageType("Info");

                return ResponseEntity
                        .status(HttpStatus.OK)
                        .body(response);
            }
        }

        FeedbackResponse response = new FeedbackResponse(
                id,
                null,
                null
        ).setMessage("Feedback not found").setMessageType("Error");

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<ArrayList<FeedbackResponse>> getAllFeedbacks() {

        ArrayList<FeedbackResponse> responses = new ArrayList<>();

        for (Feedback feedback : feedbackList) {

            FeedbackResponse response = new FeedbackResponse(
                    feedback.id,
                    feedback.customerId,
                    feedback.comment
            ).setMessage("Feedback exists").setMessageType("Info");

            responses.add(response);
        }

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(responses);
    }
}