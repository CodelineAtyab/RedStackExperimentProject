package com.reddesk.desk_api.service;

import com.reddesk.desk_api.enums.FeedbackType;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import com.reddesk.desk_api.repository.FeedbackRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class FeedbackService {
    @Autowired
    private FeedbackRepository feedbackRepository;
    @Autowired
    private CustomerService customerService;

    @PostConstruct
    public void generateDummyFeedbacks() {
        if (feedbackRepository.count() == 0) {
            List<Customer> existingCustomer = customerService.getAllCustomers();
            feedbackRepository.save(new Feedback("This is amazing !!!", FeedbackType.PRAISE, existingCustomer.get(0)));
            feedbackRepository.save(new Feedback("This is so average", FeedbackType.COMPLAIN, existingCustomer.get(1)));
            feedbackRepository.save(new Feedback("Time should be calculated as part of planning!", FeedbackType.SUGGESTION, existingCustomer.get(1)));
        }
    }

    public List<Feedback> getAllFeedbacks() { return feedbackRepository.findAll(); }
    public Feedback getSpecificFeedback(String id) {
        return feedbackRepository.findById(id).orElse(null);
    }

    public List<String> getAllCommentsOnAllFeedbacks() {
        return feedbackRepository.getAllFeedbackComments();
    }

    public Feedback createFeedback(String comment, FeedbackType type, Customer givenBy) {
        return feedbackRepository.save(new Feedback(comment, type, givenBy));
    }

    public Feedback updateExistingFeedback(String id, String comment, FeedbackType type) {
        Feedback existingFeedback = getSpecificFeedback(id);
        existingFeedback.comment = comment;
        existingFeedback.type = type;
        return feedbackRepository.save(existingFeedback);
    }

    public boolean deleteExistingFeedback(String id) {
        feedbackRepository.deleteById(id);
        return true;
    }
}
