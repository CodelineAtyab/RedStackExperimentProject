package com.example.FeedbackLinked.service;
import com.example.FeedbackLinked.model.Customer;
import com.example.FeedbackLinked.model.Feedback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackService {

    private List<Feedback> feedbacks = new ArrayList<>();

    @Autowired
    private CustomerService customerService;

    public Feedback addFeedback(Feedback feedback) {

        Customer customer = customerService.getCustomerById(
                feedback.getCustomerId());

        if (customer == null) {
            return null;
        }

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
