package com.ResponseEntity.ControllerRefactor.service;

import com.ResponseEntity.ControllerRefactor.dto.FeedbackRequest;
import com.ResponseEntity.ControllerRefactor.dto.FeedbackResponse;
import com.ResponseEntity.ControllerRefactor.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FeedbackService {

    private List<Feedback> feedbacks = new ArrayList<>();

    public boolean feedbackExists(String feedbackId) {

        if (feedbackId == null) {
            return false;
        }

        Feedback foundFeedback = feedbacks.stream()
                .filter(currFeedback -> feedbackId.equals(currFeedback.getId()))
                .findFirst()
                .orElse(null);

        return foundFeedback != null;
    }

    public List<FeedbackResponse> getAllFeedback() {

        List<FeedbackResponse> responses = feedbacks.stream()
                .map(feedback -> new FeedbackResponse(
                        feedback.getCustomerId(),
                        feedback.getMessage())
                        .setFeedbackId(feedback.getId())
                        .setType(feedback.getType())
                        .setStatus("Success"))
                .toList();

        return responses;
    }

    public FeedbackResponse getFeedback(String id) {

        Feedback foundFeedback = feedbacks.stream()
                .filter(currFeedback -> currFeedback.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (foundFeedback != null) {

            FeedbackResponse response = new FeedbackResponse(
                    foundFeedback.getCustomerId(),
                    foundFeedback.getMessage())
                    .setFeedbackId(foundFeedback.getId())
                    .setType(foundFeedback.getType())
                    .setStatus("Success");

            return response;
        }

        return null;
    }

    public FeedbackResponse addFeedback(FeedbackRequest request) {

        Feedback feedback = new Feedback();

        feedback.setId(UUID.randomUUID().toString());
        feedback.setCustomerId(request.customerId);
        feedback.setMessage(request.message);
        feedback.setType(request.type);

        feedbacks.add(feedback);

        FeedbackResponse response = new FeedbackResponse(
                feedback.getCustomerId(),
                feedback.getMessage())
                .setFeedbackId(feedback.getId())
                .setType(feedback.getType())
                .setStatus("Created");

        return response;
    }

    public FeedbackResponse updateFeedback(
            String id, FeedbackRequest request) {

        Feedback foundFeedback = feedbacks.stream()
                .filter(currFeedback -> currFeedback.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (foundFeedback != null) {

            foundFeedback.setCustomerId(request.customerId);
            foundFeedback.setMessage(request.message);
            foundFeedback.setType(request.type);

            FeedbackResponse response = new FeedbackResponse(
                    foundFeedback.getCustomerId(),
                    foundFeedback.getMessage())
                    .setFeedbackId(foundFeedback.getId())
                    .setType(foundFeedback.getType())
                    .setStatus("Feedback updated");

            return response;
        }

        return null;
    }

    public FeedbackResponse deleteFeedback(String id) {

        Feedback foundFeedback = feedbacks.stream()
                .filter(currFeedback -> currFeedback.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (foundFeedback != null) {

            feedbacks.remove(foundFeedback);

            FeedbackResponse response = new FeedbackResponse(
                    foundFeedback.getCustomerId(),
                    foundFeedback.getMessage())
                    .setFeedbackId(foundFeedback.getId())
                    .setType(foundFeedback.getType())
                    .setStatus("Feedback deleted");

            return response;
        }

        return null;
    }

    public FeedbackResponse deleteAllFeedback() {

        feedbacks.clear();

        FeedbackResponse response = new FeedbackResponse(null, null)
                .setStatus("All feedback deleted");

        return response;
    }
}