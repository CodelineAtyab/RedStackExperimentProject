package com.redstack.controllerstatuscodes.service;

import com.redstack.controllerstatuscodes.enums.FeedbackType;
import com.redstack.controllerstatuscodes.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class FeedbackService {

    private ArrayList<Feedback> feedbackList = new ArrayList<>();

    public ArrayList<Feedback> getAllFeedback() {
        return feedbackList;
    }

    public Feedback getFeedbackById(String id) {

        for (Feedback feedback : feedbackList) {
            if (feedback.getId().equals(id)) {
                return feedback;
            }
        }

        return null;
    }

    public Feedback addFeedback(Feedback feedback) {
        feedbackList.add(feedback);
        return feedback;
    }

    public Feedback updateFeedback(String id, String comment,
                                   FeedbackType type, String belongsToId) {

        Feedback feedback = getFeedbackById(id);

        if (feedback == null) {
            return null;
        }

        feedback.setComment(comment);
        feedback.setType(type);
        feedback.setBelongsToId(belongsToId);

        return feedback;
    }

    public boolean deleteFeedback(String id) {

        Feedback feedback = getFeedbackById(id);

        if (feedback == null) {
            return false;
        }

        feedbackList.remove(feedback);

        return true;
    }

    public void deleteAllFeedback() {
        feedbackList.clear();
    }

    public void deleteFeedbackByCustomerId(String customerId) {

        feedbackList.removeIf(
                feedback -> feedback.getBelongsToId().equals(customerId)
        );
    }
}