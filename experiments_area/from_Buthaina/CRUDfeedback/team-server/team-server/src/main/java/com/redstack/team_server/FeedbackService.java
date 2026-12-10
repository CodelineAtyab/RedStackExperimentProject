package com.redstack.team_server;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackService {

    private final List<Feedback> feedbackList = new ArrayList<>();

    private int nextId = 1;

    public Feedback addFeedback(Feedback feedback) {
        feedback.setId(nextId++);
        feedbackList.add(feedback);
        return feedback;
    }

    public List<Feedback> getAllFeedback() {
        return feedbackList;
    }

    public Feedback updateFeedback(int id, String message) {
        for (Feedback feedback : feedbackList) {
            if (feedback.getId() == id) {
                feedback.setMessage(message);
                return feedback;
            }
        }
        return null;
    }

    public boolean deleteFeedback(int id) {
        return feedbackList.removeIf(feedback -> feedback.getId() == id);
    }
}
