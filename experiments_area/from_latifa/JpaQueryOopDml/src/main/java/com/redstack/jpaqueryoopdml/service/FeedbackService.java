package com.redstack.jpaqueryoopdml.service;

import com.redstack.jpaqueryoopdml.model.Feedback;
import com.redstack.jpaqueryoopdml.enums.FeedbackType;
import com.redstack.jpaqueryoopdml.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    // Get all feedback
    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }

    // Get feedback by ID
    public Feedback getSpecificFeedback(String id) {
        return feedbackRepository.findById(id).orElse(null);
    }

    // Add feedback
    public Feedback addFeedback(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    // Update feedback
    public Feedback updateFeedback(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    // Delete feedback
    public void deleteFeedback(String id) {
        feedbackRepository.deleteById(id);
    }

    // Delete feedback belonging to a customer
    @Transactional
    public void deleteFeedbackByCustomerId(String customerId) {
        feedbackRepository.deleteByCustomer_Id(customerId);
    }

    // Task #860 - Get feedback by type
    public List<Feedback> getFeedbacksByType(FeedbackType type) {
        return feedbackRepository.findFeedbacksByType(type);
    }

    // Task #860 - Get feedback by customer name
    public List<Feedback> getFeedbacksByCustomerName(String name) {
        return feedbackRepository.findFeedbacksByCustomerName(name);
    }
}