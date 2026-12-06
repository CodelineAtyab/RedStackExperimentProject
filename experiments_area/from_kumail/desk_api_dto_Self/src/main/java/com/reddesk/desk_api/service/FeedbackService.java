package com.reddesk.desk_api.service;

import com.reddesk.desk_api.enums.FeedbackType;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import com.reddesk.desk_api.repository.CustomerRepository;
import com.reddesk.desk_api.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public Optional<Feedback> getFeedbackById(String id) {
        return feedbackRepository.findById(id);
    }

    public Optional<Feedback> createFeedback(String customerId, String message, FeedbackType type) {
        Optional<Customer> customerOpt = customerRepository.findById(customerId);
        if (customerOpt.isEmpty()) {
            return Optional.empty();
        }
        Feedback feedback = new Feedback(message, type, customerOpt.get());
        return Optional.of(feedbackRepository.save(feedback));
    }

    public Optional<Feedback> updateFeedback(String id, String message, FeedbackType type) {
        Optional<Feedback> existing = feedbackRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        Feedback feedback = existing.get();
        feedback.message = message;
        if (type != null) {
            feedback.type = type;
        }
        return Optional.of(feedbackRepository.save(feedback));
    }

    public boolean deleteFeedback(String id) {
        if (!feedbackRepository.existsById(id)) {
            return false;
        }
        feedbackRepository.deleteById(id);
        return true;
    }
}
