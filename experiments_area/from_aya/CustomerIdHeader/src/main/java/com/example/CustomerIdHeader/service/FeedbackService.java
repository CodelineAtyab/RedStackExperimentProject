
package com.example.CustomerIdHeader.service;

import com.example.CustomerIdHeader.dto.FeedbackRequest;
import com.example.CustomerIdHeader.model.Customer;
import com.example.CustomerIdHeader.model.Feedback;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackService {

    private List<Feedback> feedbacks = new ArrayList<>();
    private int nextId = 1;

    private CustomerService customerService;

    public FeedbackService(CustomerService customerService) {
        this.customerService = customerService;
    }

    public ResponseEntity<?> addFeedback(
            String customerId, FeedbackRequest request) {

        Customer customer = customerService.getCustomerById(customerId);

        if (customer == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Customer not found");
        }

        Feedback feedback = new Feedback();

        feedback.setId("f" + nextId);
        feedback.getComment(request.getComment());
        feedback.setCustomerId(customerId);
        feedback.setType(request.getType());

        nextId++;

        feedbacks.add(feedback);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(feedback);
    }

    public ResponseEntity<?> getAllFeedback() {
        return ResponseEntity.ok(feedbacks);
    }

    public ResponseEntity<?> getFeedback(String id) {

        for (Feedback feedback : feedbacks) {
            if (feedback.getId().equals(id)) {
                return ResponseEntity.ok(feedback);
            }
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Feedback not found");
    }

    public ResponseEntity<?> badFeedback(
            FeedbackRequest request, String message) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(message);
    }
}
