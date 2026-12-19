package com.example.employee_api.Service;

import java.util.List;
import java.util.Optional;

import com.example.employee_api.Exceptions.FeedbackNotFoundException;
import com.example.employee_api.Exceptions.InvalidFeedbackCustomerException;
import com.example.employee_api.Model.Customer;
import com.example.employee_api.Model.Feedback;
import com.example.employee_api.enums.FeedbackType;
import com.example.employee_api.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FeedbackService {
    private final FeedbackRepository feedbackRepository;
    private final CustomerService customerService;

    @Autowired
    public FeedbackService(FeedbackRepository feedbackRepository, CustomerService customerService) {
        this.feedbackRepository = feedbackRepository;
        this.customerService = customerService;
    }

    public List<Feedback> getAll() {
        return feedbackRepository.findAll();
    }

    public List<Feedback> findByType(FeedbackType type) {
        return feedbackRepository.findByType(type);
    }

    public List<Feedback> findByCustomerName(String customerName) {
        return feedbackRepository.findByCustomerName(customerName);
    }

    public Feedback findById(String id) {
        Optional<Feedback> feedback = feedbackRepository.findById(id);
        if (feedback.isEmpty()) {
            throw new FeedbackNotFoundException("Feedback with ID " + id + " not found.");
        }
        return feedback.get();
    }

    public List<Feedback> findByCustomerId(String customerId) {
        return feedbackRepository.findFeedbackForCustomer(customerId);
    }

    public Feedback create(Feedback feedback, String customerId) {
        feedback.customer = findCustomer(customerId);
        return feedbackRepository.save(feedback);
    }

    public Feedback update(String id, Feedback updatedFeedback, String customerId) {
        Feedback existingFeedback = findById(id);
        existingFeedback.message = updatedFeedback.message;
        existingFeedback.type = updatedFeedback.type;
        existingFeedback.customer = findCustomer(customerId);
        return feedbackRepository.save(existingFeedback);
    }

    public void delete(String id) {
        feedbackRepository.delete(findById(id));
    }

    public void deleteByCustomerId(String customerId) {
        List<Feedback> customerFeedback = findByCustomerId(customerId);
        feedbackRepository.deleteAll(customerFeedback);
    }

    private Customer findCustomer(String customerId) {
        if (!customerService.exists(customerId)) {
            throw new InvalidFeedbackCustomerException("customer " + customerId + " does not exist");
        }
        return customerService.findById(customerId);
    }
}
