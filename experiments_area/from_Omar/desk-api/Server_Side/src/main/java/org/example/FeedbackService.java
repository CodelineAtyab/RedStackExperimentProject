package org.example;

import org.example.repository.CustomerRepository;
import org.example.repository.FeedbackRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final CustomerRepository customerRepository;

    public FeedbackService(FeedbackRepository feedbackRepository, CustomerRepository customerRepository) {
        this.feedbackRepository = feedbackRepository;
        this.customerRepository = customerRepository;
    }

    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }

    public Feedback getFeedbackById(String id) {
        return feedbackRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Feedback with ID " + id + " not found."));
    }

    public Feedback createFeedback(String id, String message, String customerId, FeedbackType type) {
        Feedback feedback = new Feedback();
        feedback.setMessage(message);
        feedback.setType(type);
        if (customerId != null && !customerId.isBlank()) {
            Customer customer = customerRepository.findById(customerId)
                    .orElseThrow(() -> new NoSuchElementException("Customer with ID " + customerId + " not found."));
            feedback.setCustomer(customer);
        }
        return feedbackRepository.save(feedback);
    }

    public Feedback updateFeedback(String id, String message) {
        Feedback existing = getFeedbackById(id);
        existing.setMessage(message);
        return feedbackRepository.save(existing);
    }

    public Feedback updateFeedback(String id, String message, FeedbackType type) {
        Feedback existing = getFeedbackById(id);
        existing.setMessage(message);
        if (type != null) {
            existing.setType(type);
        }
        return feedbackRepository.save(existing);
    }

    public void deleteFeedback(String id) {
        if (!feedbackRepository.existsById(id)) {
            throw new NoSuchElementException("Feedback with ID " + id + " not found.");
        }
        feedbackRepository.deleteById(id);
    }

    public List<Feedback> getFeedbackByCustomerId(String customerId) {
        return feedbackRepository.findAll().stream()
                .filter(f -> customerId != null && customerId.equals(f.getCustomerId()))
                .toList();
    }

    public List<Feedback> getFeedbackByType(FeedbackType type) {
        return feedbackRepository.findByType(type);
    }

    public List<Feedback> getFeedbackByCustomerName(String customerName) {
        return feedbackRepository.findByCustomerName(customerName);
    }
}