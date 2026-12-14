package com.dto.objectchaining.service;

import com.dto.objectchaining.dto.FeedbackRequest;
import com.dto.objectchaining.dto.FeedbackResponse;
import com.dto.objectchaining.model.Feedback;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FeedbackService {

    private List<Feedback> feedbacks = new ArrayList<>();

    private final CustomerService customerService;

    public FeedbackService(CustomerService customerService) {
        this.customerService = customerService;
    }

    public ResponseEntity<List<FeedbackResponse>> getAllFeedback() {

        List<FeedbackResponse> responses = feedbacks.stream()
                .map(feedback -> new FeedbackResponse(
                        feedback.getCustomerId(),
                        feedback.getMessage())
                        .setFeedbackId(feedback.getId())
                        .setStatus("Success"))
                .toList();

        return ResponseEntity.status(200).body(responses);
    }

    public ResponseEntity<FeedbackResponse> getFeedback(String id) {

        Feedback foundFeedback = feedbacks.stream()
                .filter(currFeedback -> currFeedback.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (foundFeedback != null) {

            FeedbackResponse response = new FeedbackResponse(
                    foundFeedback.getCustomerId(),
                    foundFeedback.getMessage())
                    .setFeedbackId(foundFeedback.getId());

            return ResponseEntity.status(200).body(response);
        }

        FeedbackResponse response = new FeedbackResponse(null, null)
                .setStatus("Feedback " + id + " not found");

        return ResponseEntity.status(404).body(response);
    }

    public ResponseEntity<FeedbackResponse> addFeedback(
            FeedbackRequest request) {

        if (!customerService.customerExists(request.customerId)) {

            FeedbackResponse response = new FeedbackResponse(
                    request.customerId,
                    request.message)
                    .setStatus("Customer not found");

            return ResponseEntity.status(404).body(response);
        }

        Feedback feedback = new Feedback();

        feedback.setId(UUID.randomUUID().toString());
        feedback.setCustomerId(request.customerId);
        feedback.setMessage(request.message);

        feedbacks.add(feedback);

        FeedbackResponse response = new FeedbackResponse(
                feedback.getCustomerId(),
                feedback.getMessage())
                .setFeedbackId(feedback.getId())
                .setStatus("Created");

        return ResponseEntity.status(201).body(response);
    }
}