package com.redstack.feedbackcrudcustomerlink.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.redstack.feedbackcrudcustomerlink.model.Customer;
import com.redstack.feedbackcrudcustomerlink.model.Feedback;
import com.redstack.feedbackcrudcustomerlink.model.FeedbackType;
import com.redstack.feedbackcrudcustomerlink.repository.CustomerRepository;
import com.redstack.feedbackcrudcustomerlink.repository.FeedbackRepository;

@Service
public class FeedbackService {

    private static final Logger log = LoggerFactory.getLogger(FeedbackService.class);

    private final FeedbackRepository feedbackRepository;
    private final CustomerRepository customerRepository;

    public FeedbackService(FeedbackRepository feedbackRepository, CustomerRepository customerRepository) {
        this.feedbackRepository = feedbackRepository;
        this.customerRepository = customerRepository;
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public Optional<Feedback> getFeedbackById(String id) {
        return feedbackRepository.findById(id);
    }

    public List<Feedback> getFeedbackByCustomerId(String customerId) {
        if (!customerRepository.existsById(customerId)) {
            return null;
        }
        return feedbackRepository.findByCustomer_Id(customerId);
    }

    public List<Feedback> getFeedbackByType(FeedbackType type) {
        List<Feedback> result = feedbackRepository.findByFeedbackType(type);
        log.info("Found {} feedback records of type {}", result.size(), type);
        return result;
    }

    public List<Feedback> getFeedbackByCustomerName(String name) {
        List<Feedback> result = feedbackRepository.findByCustomerName(name.trim());
        log.info("Found {} feedback records written by customer '{}'", result.size(), name.trim());
        return result;
    }

    public Feedback createFeedback(Feedback feedback, String customerId) {
        Customer customer = findCustomer(customerId);
        if (customer == null) {
            return null;
        }
        feedback.customer = customer;
        log.info("Creating feedback of type {} for customer {}", feedback.type, customerId);
        return feedbackRepository.save(feedback);
    }

    public Optional<Feedback> updateFeedback(String id, Feedback request, String customerId) {
        Optional<Feedback> existing = feedbackRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        Customer customer = findCustomer(customerId);
        if (customer == null) {
            return Optional.empty();
        }
        Feedback feedback = existing.get();
        feedback.message = request.message;
        feedback.customer = customer;
        feedback.type = request.type;
        return Optional.of(feedbackRepository.save(feedback));
    }

    public boolean deleteFeedback(String id) {
        if (!feedbackRepository.existsById(id)) {
            return false;
        }
        feedbackRepository.deleteById(id);
        return true;
    }

    public void deleteAllFeedback() {
        feedbackRepository.deleteAll();
    }

    private Customer findCustomer(String customerId) {
        if (customerId == null) {
            return null;
        }
        return customerRepository.findById(customerId).orElse(null);
    }
}
