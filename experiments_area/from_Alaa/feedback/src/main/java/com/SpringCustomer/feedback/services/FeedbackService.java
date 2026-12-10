package com.SpringCustomer.feedback.services;

import com.SpringCustomer.feedback.models.Customer;
import com.SpringCustomer.feedback.models.Feedback;
import com.SpringCustomer.feedback.enums.FeedbackType;
import com.SpringCustomer.feedback.repository.FeedbackRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackService {

   @Autowired
   private FeedbackRepository feedbackRepository;

   @Autowired
   private CustomerService customerService;

    // Initialize dummy feedback
    @PostConstruct
    public void generateDummyFeedbacks() {
        List<Customer> existingCustomers = customerService.getAllCustomers();

        if (feedbackRepository.count() == 0 && existingCustomers.size() >= 2) {
            feedbackRepository.save(new Feedback("This is amazing!", FeedbackType.PRAISE, existingCustomers.get(0)));
            feedbackRepository.save( new Feedback("The service needs improvement", FeedbackType.COMPLAIN, existingCustomers.get(1)));
            feedbackRepository.save(new Feedback("Add more features to the application", FeedbackType.SUGGESTION, existingCustomers.get(1)));
        }
    }

    // Get all feedback
    public List<Feedback> getAllFeedback() {return feedbackRepository.findAll();}

    // Get specific feedback by ID
    public Feedback getSpecificFeedback(String id) {
        return feedbackRepository.findById(id).orElse(null);
    }

    // Register new feedback
    public Feedback registerFeedback(Feedback incomingFeedbackObj) {
        return feedbackRepository.save(incomingFeedbackObj);
    }

    // Update existing feedback
    public Feedback updateExistingFeedback(String id, Feedback incomingFeedbackObj) {
        Feedback existingFeedback = getSpecificFeedback(id);
        existingFeedback.setMessage(incomingFeedbackObj.getMessage());
        return feedbackRepository.save(existingFeedback);
    }

    // Get all feedback comments
    public List<String> getAllComments() {
        return feedbackRepository.getAllComments();
    }

    // Get feedback by type
    public List<Feedback> getFeedbackByType(FeedbackType type) {
        return feedbackRepository.getFeedbackByType(type);
    }

    // Get feedback by customer name
    public List<Feedback> getAllFeedbackBySpecificCustomer(String name) {
        return feedbackRepository.getAllFeedbackBySpecificCustomer(name);
    }

    // Delete specific feedback
    public Boolean deleteSpecific(String id) {
        Feedback existingFeedback = getSpecificFeedback(id);
        if (existingFeedback == null) {
            return false;
        }
        feedbackRepository.deleteById(id);
        return true;
    }

    // Delete all feedback
    public Boolean deleteAll() {
        feedbackRepository.deleteAll();
        return true;
    }
}