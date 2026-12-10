package com.redstack.feedbackcrudcustomerlink.service;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.redstack.feedbackcrudcustomerlink.model.Customer;
import com.redstack.feedbackcrudcustomerlink.model.Feedback;
import com.redstack.feedbackcrudcustomerlink.model.FeedbackType;
import com.redstack.feedbackcrudcustomerlink.repository.CustomerRepository;
import com.redstack.feedbackcrudcustomerlink.repository.FeedbackRepository;

@Service
public class FeedbackService {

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
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found: id=" + customerId);
        }
        return feedbackRepository.findByCustomer_Id(customerId);
    }

    public Feedback createFeedback(Feedback feedback, String customerId) {
        Customer customer = requireExistingCustomer(customerId);
        requireType(feedback.type);
        feedback.customer = customer;
        return feedbackRepository.save(feedback);
    }

    public Optional<Feedback> updateFeedback(String id, Feedback request, String customerId) {
        Optional<Feedback> existing = feedbackRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        Customer customer = requireExistingCustomer(customerId);
        requireType(request.type);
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

    private void requireType(FeedbackType type) {
        if (type == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Feedback type is required: PRAISE, COMPLAIN or SUGGESTION");
        }
    }

    private Customer requireExistingCustomer(String customerId) {
        if (customerId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Customer id is required");
        }
        return customerRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Customer does not exist: customerId=" + customerId));
    }
}
