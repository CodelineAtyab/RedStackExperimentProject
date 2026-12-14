
package com.example.EnumRefactorSpring.Security.service;

import com.example.EnumRefactorSpring.Security.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackService {

    private List<Feedback> feedbacks = new ArrayList<>();
    private int nextId = 1;
    private CustomerService customerService;

    public FeedbackService(CustomerService customerService) {
        this.customerService = customerService;
    }

    public Feedback addFeedback(Feedback feedback) {

        if (customerService.getCustomerById(feedback.getCustomerId()) == null) {
            return null;
        }

        feedback.setId("f" + nextId);
        nextId++;

        feedbacks.add(feedback);
        return feedback;
    }

    public List<Feedback> getAllFeedback() {
        return feedbacks;
    }

    public Feedback getFeedbackById(String id) {
        for (Feedback feedback : feedbacks) {
            if (feedback.getId().equals(id)) {
                return feedback;
            }
        }
        return null;
    }

    public Feedback updateFeedback(String id, Feedback updatedFeedback) {

        Feedback existingFeedback = getFeedbackById(id);

        if (existingFeedback == null) {
            return null;
        }

        existingFeedback.setMessage(updatedFeedback.getMessage());
        existingFeedback.setType(updatedFeedback.getType());

        return existingFeedback;
    }

    public boolean deleteFeedback(String id) {

        Feedback feedback = getFeedbackById(id);

        if (feedback == null) {
            return false;
        }

        feedbacks.remove(feedback);
        return true;
    }
}
