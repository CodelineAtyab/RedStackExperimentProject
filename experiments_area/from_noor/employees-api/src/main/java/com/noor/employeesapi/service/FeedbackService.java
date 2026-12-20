package com.noor.employeesapi.service;

import com.noor.employeesapi.model.Customer;
import com.noor.employeesapi.model.Feedback;
import com.noor.employeesapi.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.noor.employeesapi.enums.FeedbackType;

import java.util.List;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private CustomerService customerService;

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public Feedback getFeedbackById(String id) {
        return feedbackRepository.findById(id).orElse(null);
    }

    public Feedback addFeedback(Feedback feedback) {

        if (feedback.getByCustomer() == null
                || feedback.getByCustomer().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Customer not found");
        }

        Customer customer = customerService.getCustomerById(
                feedback.getByCustomer().getId());

        if (customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Customer not found");
        }

        feedback.setByCustomer(customer);
        feedback.setId(null);

        return feedbackRepository.save(feedback);
    }

    public Feedback updateFeedback(String id, Feedback updated) {

        if (updated.getByCustomer() == null
                || updated.getByCustomer().getId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Customer not found");
        }

        Customer customer = customerService.getCustomerById(
                updated.getByCustomer().getId());

        if (customer == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Customer not found");
        }

        Feedback feedback = getFeedbackById(id);

        if (feedback != null) {
            feedback.setByCustomer(customer);
            feedback.setMessage(updated.getMessage());
            feedback.setRating(updated.getRating());
            feedback.setType(updated.getType());

            return feedbackRepository.save(feedback);
        }

        return null;
    }

    public boolean deleteFeedback(String id) {
        Feedback feedback = getFeedbackById(id);

        if (feedback != null) {
            feedbackRepository.deleteById(id);
            return true;
        }

        return false;
    }

    public List<Feedback> getFeedbackByCustomer(String customerId) {

        if (customerService.getCustomerById(customerId) == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Customer not found");
        }

        return feedbackRepository.findByByCustomer_Id(customerId);
    }

    public List<Feedback> getFeedbackByType(FeedbackType type) {
        return feedbackRepository.findFeedbackByType(type);
    }

    public List<Feedback> getFeedbackByCustomerName(String name) {
        return feedbackRepository.findFeedbackByCustomerName(name);
    }
}