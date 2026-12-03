package com.RedStack.DeskAPIs.service;

import com.RedStack.DeskAPIs.enums.FeedbackType;
import com.RedStack.DeskAPIs.model.Feedback;
import org.springframework.stereotype.Service;
import java.util.ArrayList;

@Service
public class FeedbackService {
    private final ArrayList<Feedback> feedbackList = new ArrayList<>();
    private final CustomerService customerService;
    private int nextId = 1;

    public FeedbackService(CustomerService customerService) {
        this.customerService = customerService;
    }

    public Feedback registerFeedback(String customerId, String comment, FeedbackType type) {
        if (!customerService.customerExists(customerId)) {
            return null;
        }
        String id = "f" + nextId++;
        Feedback feedback = new Feedback(id, customerId, comment, type);
        feedbackList.add(feedback);
        return feedback;
    }

    public Feedback getSpecificFeedback(String id) {
        for (Feedback feedback : feedbackList) {
            if (feedback.id.equals(id)) {
                return feedback;
            }
        }
        return null;
    }

    public ArrayList<Feedback> getAllFeedbacks() {
        return feedbackList;
    }

    public Feedback updateFeedback(String id, String customerId, String comment, FeedbackType type) {
        Feedback feedback = getSpecificFeedback(id);
        if (feedback == null || !customerService.customerExists(customerId)) {
            return null;
        }
        feedback.customerId = customerId;
        feedback.comment = comment;
        feedback.type = type;
        return feedback;
    }

    public boolean deleteFeedback(String id) {
        Feedback feedback = getSpecificFeedback(id);
        if (feedback == null) {
            return false;
        }
        return feedbackList.remove(feedback);
    }

    public void deleteAllFeedbacks() {
        feedbackList.clear();
    }

}
