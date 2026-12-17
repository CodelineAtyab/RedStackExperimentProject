package com.redstack.employees.service;

import com.redstack.employees.enums.FeedbackType;
import com.redstack.employees.Feedback;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class FeedbackService {

    @Autowired
    private CustomerService customerService;

    private List<Feedback> feedbacks = new ArrayList<>();

    // Check if customer exists
    public boolean customerExists(String customerId) {
        return customerService.getCustomerById(customerId) != null;
    }

    // Add feedback
    public Feedback addFeedback(Feedback feedback) {
        if (!customerExists(feedback.getCustomerId())) {
            return null;
        }

        feedbacks.add(feedback);
        return feedback;
    }

    // Get all feedback
    public List<Feedback> getAllFeedback() {
        return feedbacks;
    }

    // Get feedback by ID
    public Feedback getFeedbackById(String id) {
        for (Feedback feedback : feedbacks) {
            if (Objects.equals(feedback.getId(), id)) {
                return feedback;
            }
        }
        return null;
    }

    // Update feedback
    public Feedback updateFeedback(String id, Feedback updatedFeedback) {

        Feedback feedback = getFeedbackById(id);

        if (feedback == null ||
                !customerExists(updatedFeedback.getCustomerId())) {
            return null;
        }

        feedback.setMessage(updatedFeedback.getMessage());
        feedback.setCustomerId(updatedFeedback.getCustomerId());

        return feedback;
    }

    // Delete feedback
    public boolean deleteFeedback(String id) {
        return feedbacks.removeIf(
                feedback -> Objects.equals(feedback.getId(), id));
    }

    // Get feedback belonging to one customer
    public List<Feedback> getCustomerFeedback(String customerId) {
        return feedbacks.stream()
                .filter(feedback -> Objects.equals(
                        feedback.getCustomerId(), customerId))
                .toList();
    }

    // Delete feedback belonging to a customer
    public void deleteCustomerFeedback(String customerId) {
        feedbacks.removeIf(feedback -> Objects.equals(
                feedback.getCustomerId(), customerId));
    }
}