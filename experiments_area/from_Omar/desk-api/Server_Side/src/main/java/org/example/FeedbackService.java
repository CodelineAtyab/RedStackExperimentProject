package org.example;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FeedbackService {

    private final Datastore datastore;

    public FeedbackService() {
        this.datastore = new Datastore();
    }

    public FeedbackService(Datastore datastore) {
        this.datastore = datastore;
    }

    public List<Feedback> getAllFeedbacks() {
        return datastore.getFeedbackList();
    }

    public Feedback getFeedbackById(String id) {
        return datastore.getFeedbackList().stream()
                .filter(f -> f.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Feedback with ID " + id + " not found."));
    }

    public Feedback createFeedback(String id, String message, String customerId) {
        Feedback feedback = new Feedback(id, message, customerId);
        datastore.getFeedbackList().add(feedback);
        return feedback;
    }

    public Feedback updateFeedback(String id, String message) {
        List<Feedback> feedbacks = datastore.getFeedbackList();
        for (int i = 0; i < feedbacks.size(); i++) {
            Feedback existing = feedbacks.get(i);
            if (existing.id().equals(id)) {
                Feedback updated = new Feedback(id, message, existing.customerId());
                feedbacks.set(i, updated);
                return updated;
            }
        }
        throw new NoSuchElementException("Feedback with ID " + id + " not found.");
    }

    public void deleteFeedback(String id) {
        boolean removed = datastore.getFeedbackList().removeIf(f -> f.id().equals(id));
        if (!removed) {
            throw new NoSuchElementException("Feedback with ID " + id + " not found.");
        }
    }
}