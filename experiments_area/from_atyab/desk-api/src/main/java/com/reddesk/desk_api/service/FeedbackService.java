package com.reddesk.desk_api.service;

import com.reddesk.desk_api.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackService {
    private final List<Feedback> feedbackStore = new ArrayList<>();

    public List<Feedback> getAllFeedbacks() { return feedbackStore; }
    public Feedback getSpecificFeedback(String id) {
        Feedback feedbackObjFound = feedbackStore.stream().filter((currFeedback) -> {
            return currFeedback.id.equals(id);
        }).findFirst().get();

        return feedbackObjFound;
    }

    public Feedback createFeedback(String comment, String type) {
        Feedback feedbackToAdd = new Feedback(comment, type);
        feedbackStore.add(feedbackToAdd);
        return feedbackToAdd;
    }

    public Feedback updateExistingFeedback(String id, String comment, String type) {
        Feedback feedbackObjFound = getSpecificFeedback(id);
        feedbackObjFound.comment = comment;
        feedbackObjFound.type = type;
        return feedbackObjFound;
    }

    public boolean deleteExistingFeedback(String id) {
        Feedback feedbackObjFound = getSpecificFeedback(id);
        feedbackStore.remove(feedbackObjFound);
        return true;
    }
}
