package com.redstack.customeridinheader.service;

import com.redstack.customeridinheader.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class FeedbackService {

    private ArrayList<Feedback> feedbacks = new ArrayList<>();

    public ArrayList<Feedback> getAllFeedbacks() {
        return feedbacks;
    }

    public Feedback getSpecificFeedback(String id) {

        for (Feedback feedback : feedbacks) {
            if (feedback.getId().equals(id)) {
                return feedback;
            }
        }

        return null;
    }

    public void addFeedback(Feedback feedback) {
        feedbacks.add(feedback);
    }

    public void updateFeedback(Feedback updatedFeedback) {

        for (int i = 0; i < feedbacks.size(); i++) {
            if (feedbacks.get(i).getId().equals(updatedFeedback.getId())) {
                feedbacks.set(i, updatedFeedback);
                return;
            }
        }
    }

    public void deleteFeedback(String id) {
        feedbacks.removeIf(feedback -> feedback.getId().equals(id));
    }

    public void deleteFeedbackByCustomerId(String customerId) {
        feedbacks.removeIf(feedback ->
                feedback.getBelongsToId().equals(customerId));
    }
}