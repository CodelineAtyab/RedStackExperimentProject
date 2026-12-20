package com.redstack.EmployeesApi.service;

import com.redstack.EmployeesApi.model.Customer;
import com.redstack.EmployeesApi.model.Feedback;
import com.redstack.EmployeesApi.repository.CustomerRepository;
import com.redstack.EmployeesApi.repository.FeedbackRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.redstack.EmployeesApi.enums.FeedbackType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {
    private final FeedbackRepository feedbackRepository;
    private final CustomerRepository customerRepository;
    private static final Logger logger = LoggerFactory.getLogger(FeedbackService.class);

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            CustomerRepository customerRepository) {
        this.feedbackRepository = feedbackRepository;
        this.customerRepository = customerRepository;
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public Optional<Feedback> getFeedbackById(String id) {
        return feedbackRepository.findById(id);
    }

    public Optional<Feedback> createFeedback(
            String customerId,
            Feedback feedback) {
        Optional<Customer> customer =
                customerRepository.findById(customerId);

        if (customer.isEmpty()) {
            return Optional.empty();
        }

        feedback.setCustomer(customer.get());
        return Optional.of(feedbackRepository.save(feedback));
    }

    public Optional<Feedback> updateFeedback(
            String id,
            Feedback replacement,
            String customerId) {
        Optional<Customer> customer =
                customerRepository.findById(customerId);

        if (customer.isEmpty()) {
            return Optional.empty();
        }

        return feedbackRepository.findById(id).map(existing -> {
            existing.setMessage(replacement.getMessage());
            existing.setType(replacement.getType());
            existing.setCustomer(customer.get());
            return feedbackRepository.save(existing);
        });
    }

    public Optional<Feedback> deleteFeedback(String id) {
        return feedbackRepository.findById(id).map(feedback -> {
            feedbackRepository.delete(feedback);
            return feedback;
        });
    }

    public List<Feedback> getFeedbackForCustomer(String customerId) {
        return feedbackRepository.findByCustomer_Id(customerId);
    }

    @Transactional
    public void deleteFeedbackForCustomer(String customerId) {
        feedbackRepository.deleteByCustomer_Id(customerId);
    }

    public List<Feedback> getFeedbackByType(FeedbackType type) {
        return feedbackRepository.findAllByType(type);
    }

    public List<Feedback> getFeedbackByCustomerName(String name) {
        return feedbackRepository.findAllByCustomerName(name);
    }
}