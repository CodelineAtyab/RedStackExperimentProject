package com.redstack.swaggerjpaoracle.service;

import com.redstack.swaggerjpaoracle.model.Feedback;
import com.redstack.swaggerjpaoracle.repository.FeedbackRepository;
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
}