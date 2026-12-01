package org.example;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FeedbackService {
    private final List<Feedback> feedbacks = new ArrayList<>();

    public List<Feedback> getAllFeedbacks() {
        return feedbacks;
    }

    public Feedback getFeedbackById(String id) {
        return feedbacks.stream()
                .filter(f -> f.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Feedback with ID " + id + " not found."));
    }

    public Feedback createFeedback(String id, String message, String customerId) {
        return createFeedback(id, message, customerId, null);
    }

    public Feedback createFeedback(String id, String message, String customerId, FeedbackType type) {
        Feedback feedback = new Feedback(id, message, customerId, type);
        feedbacks.add(feedback);
        return feedback;
    }

    public Feedback updateFeedback(String id, String message) {
        Feedback existing = getFeedbackById(id);
        existing.setMessage(message);
        return existing;
    }

    public Feedback updateFeedback(String id, String message, FeedbackType type) {
        Feedback existing = getFeedbackById(id);
        existing.setMessage(message);
        if (type != null) {
            existing.setType(type);
        }
        return existing;
    }

    public void deleteFeedback(String id) {
        boolean removed = feedbacks.removeIf(f -> f.getId().equals(id));
        if (!removed) {
            throw new NoSuchElementException("Feedback with ID " + id + " not found.");
        }
    }

    public List<Feedback> getFeedbackByCustomerId(String customerId) {
        List<Feedback> matches = new ArrayList<>();
        for (Feedback f : feedbacks) {
            if (customerId.equals(f.getCustomerId())) {
                matches.add(f);
            }
        }
        return matches;
    }
}