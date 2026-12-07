package com.example.CustomerIdHeader.service;

import com.example.CustomerIdHeader.dto.FeedbackRequest;
import com.example.CustomerIdHeader.dto.FeedbackResponse;
import com.example.CustomerIdHeader.model.Customer;
import com.example.CustomerIdHeader.model.Feedback;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackService {

    private List<Feedback> feedbacks = new ArrayList<>();
    private int nextId = 1;

    @Autowired
    private CustomerService customerService;

    public FeedbackResponse addFeedback(
            String customerId, FeedbackRequest request) {

        Customer customer = customerService.getCustomerById(customerId);

        if (customer == null) {
            return null;
        }

        Feedback feedback = new Feedback();

        feedback.setId("f" + nextId);
        feedback.setMessage(request.getMessage());
        feedback.setCustomerId(customerId);
        feedback.setType(request.getType());

        nextId++;

        feedbacks.add(feedback);

        return new FeedbackResponse(
                feedback.getId(),
                feedback.getMessage(),
                feedback.getCustomerId(),
                feedback.getType(),
                "Created"
        );
    }

    public List<Feedback> getAllFeedback() {
        return feedbacks;
    }

    public Feedback getFeedback(String id) {

        for (Feedback feedback : feedbacks) {
            if (feedback.getId().equals(id)) {
                return feedback;
            }
        }

        return null;
    }
}
