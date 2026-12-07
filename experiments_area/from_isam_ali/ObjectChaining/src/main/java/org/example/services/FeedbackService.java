package org.example.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.example.Customer;
import org.example.Feedback;
import org.example.enums.FeedbackType;
import org.example.repo.CustomerRepository;
import org.example.repo.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private CustomerRepository customerRepository;

    // Check whether a customer exists
    public boolean customerExists(String customerId) {
        return customerRepository.existsById(customerId);
    }

    // Retrieve all feedback
    public List<Feedback> getAll() {
        return feedbackRepository.findAll();
    }

    // Retrieve feedback by ID
    public Optional<Feedback> getOne(String id) {
        return feedbackRepository.findById(id);
    }

    // Retrieve feedback belonging to a customer
    public List<Feedback> getByCustomerId(String customerId) {
        return feedbackRepository.findAll()
                .stream()
                .filter(feedback -> customerId.equals(feedback.getCustomerId()))
                .collect(Collectors.toList());
    }

    // Retrieve all feedback of one type
    public List<Feedback> getByType(FeedbackType type) {
        return feedbackRepository.findByType(type);
    }

    // Retrieve all feedback written by a customer, searched by the customer's name
    public List<Feedback> getByCustomerName(String name) {
        return feedbackRepository.findByCustomerName(name);
    }

    // Create feedback
    public Feedback create(Feedback feedback, String customerId) {

        Optional<Customer> customerOpt = customerRepository.findById(customerId);

        if (customerOpt.isEmpty()) {
            throw new IllegalArgumentException("Customer not found");
        }

        feedback.setId(null);
        feedback.setCustomer(customerOpt.get());

        return feedbackRepository.save(feedback);
    }

    // Update feedback
    public Optional<Feedback> update(String id, Feedback updated, String customerId) {

        Optional<Feedback> existingOpt = feedbackRepository.findById(id);

        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        Feedback existing = existingOpt.get();

        if (customerId != null) {
            Optional<Customer> customerOpt = customerRepository.findById(customerId);

            if (customerOpt.isEmpty()) {
                return Optional.empty();
            }

            existing.setCustomer(customerOpt.get());
        }

        existing.setMessage(updated.getMessage());
        existing.setType(updated.getType());

        Feedback saved = feedbackRepository.save(existing);

        return Optional.of(saved);
    }

    // Delete feedback
    public boolean deleteOne(String id) {

        if (!feedbackRepository.existsById(id)) {
            return false;
        }

        feedbackRepository.deleteById(id);
        return true;
    }
}