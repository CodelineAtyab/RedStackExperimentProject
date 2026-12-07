package com.redstack.swaggerjpaoracle.service;

import com.redstack.swaggerjpaoracle.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class FeedbackService {

    private ArrayList<Feedback> feedbacks = new ArrayList<>();

    // Get all feedback
    public ArrayList<Feedback> getAllFeedbacks() {

        return feedbacks;
    }

    // Get feedback by ID
    public Feedback getSpecificFeedback(String id) {

        for (Feedback feedback : feedbacks) {

            if (feedback.getId().equals(id)) {
                return feedback;
            }
        }

        return null;
    }

    // Add feedback
    public void addFeedback(Feedback feedback) {

        feedbacks.add(feedback);
    }

    // Update feedback
    public void updateFeedback(Feedback updatedFeedback) {

        for (int i = 0; i < feedbacks.size(); i++) {

            if (feedbacks.get(i).getId().equals(updatedFeedback.getId())) {

                feedbacks.set(i, updatedFeedback);
                return;
            }
        }
    }

    // Delete feedback
    public void deleteFeedback(String id) {

        feedbacks.removeIf(feedback ->
                feedback.getId().equals(id));
    }

    // Delete feedback belonging to a customer
    public void deleteFeedbackByCustomerId(String customerId) {

        feedbacks.removeIf(feedback ->
                feedback.getBelongsToId().equals(customerId));
    }
}