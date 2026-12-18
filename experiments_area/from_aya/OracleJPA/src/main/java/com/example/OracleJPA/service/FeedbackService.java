package com.example.OracleJPA.service;

import com.example.OracleJPA.model.Customer;
import com.example.OracleJPA.model.Feedback;
import com.example.OracleJPA.repository.CustomerRepository;
import com.example.OracleJPA.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.OracleJPA.enums.FeedbackType;

import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public Feedback addFeedback(Feedback feedback) {

        Customer customer = customerRepository.findById(
                feedback.getCustomerId()).orElse(null);

        if (customer == null) {
            return null;
        }

        feedback.setCustomer(customer);

        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public Feedback getFeedbackById(String id) {
        return feedbackRepository.findById(id).orElse(null);
    }

    public List<Feedback> getCustomerFeedback(String customerId) {

        List<Feedback> customerFeedback = new ArrayList<>();

        for (Feedback feedback : feedbackRepository.findAll()) {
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

        feedback.setMessage(updatedFeedback.getMessage());
        feedback.setType(updatedFeedback.getType());

        return feedbackRepository.save(feedback);
    }

    public boolean deleteFeedback(String id) {

        Feedback feedback = getFeedbackById(id);

        if (feedback != null) {
            feedbackRepository.deleteById(id);
            return true;
        }

        return false;
    }

    public void deleteCustomerFeedback(String customerId) {

        List<Feedback> feedbacks = getCustomerFeedback(customerId);

        for (Feedback feedback : feedbacks) {
            feedbackRepository.deleteById(feedback.getId());
        }

        feedbackRepository.flush();
    }

    // get all feedback -->type
    public List<Feedback> getFeedbackByType(FeedbackType type) {
        return feedbackRepository.findFeedbackByType(type);
    }

    // get feedback -->customerName
    public List<Feedback> getFeedbackByCustomerName(String name) {
        return feedbackRepository.findFeedbackByCustomerName(name);
    }
}
