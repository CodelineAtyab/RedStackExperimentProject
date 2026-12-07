package com.reddesk.desk_api.service;

import com.reddesk.desk_api.enums.FeedbackType;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import com.reddesk.desk_api.repository.CustomerRepository;
import com.reddesk.desk_api.repository.FeedbackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    private static final Logger log = LoggerFactory.getLogger(FeedbackService.class);

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public List<Feedback> getFeedbackByType(FeedbackType type) {
        log.debug("Querying feedbacks with type={}", type);
        List<Feedback> results = feedbackRepository.findByType(type);
        if (results.isEmpty()) {
            log.warn("No feedbacks found for type={}", type);
        } else {
            log.info("Found {} feedbacks of type {}", results.size(), type);
        }
        return results;
    }

    public List<Feedback> getFeedbackByCustomerName(String name) {
        log.debug("Querying feedbacks for customer name={}", name);
        List<Feedback> results = feedbackRepository.findByCustomerName(name);
        if (results.isEmpty()) {
            log.warn("No feedbacks found for customer name={}", name);
        } else {
            log.info("Found {} feedbacks for customer {}", results.size(), name);
        }
        return results;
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
