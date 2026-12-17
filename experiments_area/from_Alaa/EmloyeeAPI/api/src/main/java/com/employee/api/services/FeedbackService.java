package com.employee.api.services;

import com.employee.api.models.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class FeedbackService {

    private final ArrayList<Feedback> listOfFeedback = new ArrayList<>();

    // Get all feedback
    public ArrayList<Feedback> getAllFeedback() {
        return listOfFeedback;
    }

    // Get feedback by ID
    public Feedback getSpecificFeedback(String id) {
        for (Feedback feedback : listOfFeedback) {
            if (feedback.id.equals(id)) {
                return feedback;
            }
        }
        return null;
    }

    // Add feedback
    public Feedback addFeedback(Feedback feedback) {
        listOfFeedback.add(feedback);
        return feedback;
    }

    // Update feedback
    public Feedback updateFeedback(String id, Feedback updatedFeedback) {
        Feedback feedback = getSpecificFeedback(id);
        if (feedback != null) {
            feedback.message = updatedFeedback.message;
            feedback.customerId = updatedFeedback.customerId;
        }
        return feedback;
    }

    // Delete feedback
    public Feedback deleteFeedback(String id) {
        Feedback feedback = getSpecificFeedback(id);
        if (feedback != null) {
            listOfFeedback.remove(feedback);
        }
        return feedback;
    }

    // Get all feedback belonging to one customer
    public ArrayList<Feedback> getCustomerFeedback(String customerId) {
        ArrayList<Feedback> customerFeedback = new ArrayList<>();
        for (Feedback feedback : listOfFeedback) {
            if (feedback.customerId.equals(customerId)) {
                customerFeedback.add(feedback);
            }
        }
        return customerFeedback;
    }

    // Delete all feedback belonging to one customer
    public void deleteCustomerFeedback(String customerId) {
        ArrayList<Feedback> customerFeedback = getCustomerFeedback(customerId);
        for (Feedback feedback : customerFeedback) {
            listOfFeedback.remove(feedback);
        }
    }
}