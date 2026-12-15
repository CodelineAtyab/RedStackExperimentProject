package com.employee.api.services;

import com.employee.api.models.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class FeedbackService {

    private final ArrayList<Feedback> listOfFeedback = new ArrayList<>();

    public ArrayList<Feedback> getAllFeedback() {
        return listOfFeedback;
    }

    public Feedback addFeedback(Feedback newFeedback) {
        listOfFeedback.add(newFeedback);
        return newFeedback;
    }

    public List<Feedback> getCustomerFeedback(String customerId) {
        return listOfFeedback.stream()
                .filter(currFeedback ->
                        Objects.equals(currFeedback.customerId, customerId))
                .toList();
    }

    public void deleteCustomerFeedback(String customerId) {
        listOfFeedback.removeIf(currFeedback ->
                Objects.equals(currFeedback.customerId, customerId));
    }

    public void deleteFeedback(Feedback feedback) {
        listOfFeedback.remove(feedback);
    }
}