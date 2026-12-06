package org.example.services;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.example.Customer;
import org.example.Feedback;
import org.example.repo.CustomerRepository;
import org.example.repo.FeedbackRepository;
import org.springframework.stereotype.Service;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final CustomerRepository customerRepository;

    public FeedbackService(
            FeedbackRepository feedbackRepository,
            CustomerRepository customerRepository) {

        this.feedbackRepository = feedbackRepository;
        this.customerRepository = customerRepository;
    }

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

    // Create feedback
    public Feedback create(Feedback feedback) {

        String customerId = feedback.getCustomerId();

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Customer not found"));

        feedback.setId(null);
        feedback.setCustomer(customer);

        return feedbackRepository.save(feedback);
    }

    // Update feedback
    public Optional<Feedback> update(String id, Feedback updated) {

        return feedbackRepository.findById(id)
                .flatMap(existing -> {

                    String customerId = updated.getCustomerId();

                    if (customerId != null) {
                        Optional<Customer> customer =
                                customerRepository.findById(customerId);

                        if (customer.isEmpty()) {
                            return Optional.empty();
                        }

                        existing.setCustomer(customer.get());
                    }

                    existing.setMessage(updated.getMessage());
                    existing.setType(updated.getType());

                    return Optional.of(feedbackRepository.save(existing));
                });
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