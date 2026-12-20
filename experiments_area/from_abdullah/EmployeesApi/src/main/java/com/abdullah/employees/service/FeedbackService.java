package com.abdullah.employees.service;

import com.abdullah.employees.Customer;
import com.abdullah.employees.Feedback;
import com.abdullah.employees.FeedbackType;
import com.abdullah.employees.repository.FeedbackRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;
    private final CustomerService customerService;

    public FeedbackService(FeedbackRepository feedbackRepository, CustomerService customerService) {
        this.feedbackRepository = feedbackRepository;
        this.customerService = customerService;
    }

    @Transactional
    public Feedback addFeedback(Feedback feedback, String customerId) {
        feedback.setCustomer(requireFeedbackCustomer(customerId));
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public List<Feedback> getFeedbackByType(FeedbackType type) {
        return feedbackRepository.findByType(type);
    }

    public List<Feedback> getFeedbackByCustomerName(String name) {
        return feedbackRepository.findByCustomerName(name.strip());
    }

    public Feedback getFeedback(String id) {
        return findFeedback(id).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Feedback " + id + " not found"));
    }

    public Optional<Feedback> findFeedback(String id) {
        return id == null ? Optional.empty() : feedbackRepository.findById(id);
    }

    @Transactional
    public Feedback updateFeedback(String id, Feedback updated, String customerId) {
        Feedback feedback = getFeedback(id);
        feedback.setCustomer(requireFeedbackCustomer(customerId));
        feedback.message = updated.message;
        feedback.type = updated.type;
        return feedbackRepository.save(feedback);
    }

    @Transactional
    public Map<String, String> deleteFeedback(String id) {
        feedbackRepository.delete(getFeedback(id));
        return Map.of("message", "Feedback " + id + " removed");
    }

    @Transactional(readOnly = true)
    public List<Feedback> getCustomerFeedback(String id) {
        customerService.getCustomer(id);
        return feedbackRepository.findByCustomer_Id(id);
    }

    @Transactional
    public Map<String, String> deleteCustomer(String id) {
        customerService.getCustomer(id);
        if (feedbackRepository.existsByCustomer_Id(id)) {
            throw customerHasFeedback();
        }
        try {
            customerService.removeCustomer(id);
        } catch (DataIntegrityViolationException exception) {
            throw customerHasFeedback();
        }
        return Map.of("message", "Customer " + id + " removed");
    }

    private Customer requireFeedbackCustomer(String customerId) {
        return customerService.findCustomer(customerId).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cannot save feedback: customer does not exist."));
    }

    private ResponseStatusException customerHasFeedback() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Delete this customer's feedback first.");
    }
}
