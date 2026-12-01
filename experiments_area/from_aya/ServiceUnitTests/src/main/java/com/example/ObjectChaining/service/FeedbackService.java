
package com.example.ObjectChaining.service;

import com.example.ObjectChaining.model.Customer;
import com.example.ObjectChaining.model.Feedback;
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

        Customer customer = customerService.getCustomerById(
                feedback.getCustomerId());

        if (customer == null) {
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

    public List<Feedback> getCustomerFeedback(String customerId) {
        List<Feedback> customerFeedback = new ArrayList<>();

        for (Feedback feedback : feedbacks) {
            if (feedback.getCustomerId().equals(customerId)) {
                customerFeedback.add(feedback);
            }
        }

        return customerFeedback;
    }

    public Feedback updateFeedback(String id, Feedback updatedFeedback) {

        Feedback feedback = getFeedbackById(id);

        if (feedback == null) {
            return null;
        }

        Customer customer = customerService.getCustomerById(
                updatedFeedback.getCustomerId());

        if (customer == null) {
            return null;
        }

        feedback.setMessage(updatedFeedback.getMessage());
        feedback.setCustomerId(updatedFeedback.getCustomerId());

        return feedback;
    }

    public boolean deleteFeedback(String id) {
        Feedback feedback = getFeedbackById(id);

        if (feedback != null) {
            feedbacks.remove(feedback);
            return true;
        }

        return false;
    }

    public void deleteCustomerFeedback(String customerId) {
        feedbacks.removeIf(
                feedback -> feedback.getCustomerId().equals(customerId));
    }
}
