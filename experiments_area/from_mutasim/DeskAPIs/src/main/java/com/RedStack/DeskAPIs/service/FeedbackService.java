package com.RedStack.DeskAPIs.service;

import com.RedStack.DeskAPIs.model.Feedback;
import org.springframework.stereotype.Service;
import java.util.ArrayList;

@Service
public class FeedbackService {

    private final ArrayList<Feedback> feedbackList = new ArrayList<>();
    private final CustomerService customerService;
    public FeedbackService(CustomerService customerService) {
        this.customerService = customerService;
    }

    public Feedback registerFeedback(String customerId, String comment) {

        if (!customerService.customerExists(customerId)) {
            return null;
        }

        String id = "f" + (feedbackList.size() + 1);
        Feedback feedback = new Feedback(
                id,
                customerId,
                comment
        );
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
}