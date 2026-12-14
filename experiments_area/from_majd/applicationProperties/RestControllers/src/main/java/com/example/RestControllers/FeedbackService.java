package com.example.RestControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class FeedbackService {
    @Autowired
    private CustomerService customerService;
    private ArrayList<Feedback> listOfFeedback = new ArrayList<>();

    public ArrayList<Feedback> getAll() {
        return listOfFeedback;
    }

    public Optional<Feedback> getById(String id) {
        return listOfFeedback.stream()
                .filter(feedback -> id.equals(feedback.id))
                .findFirst();
    }

    public ArrayList<Feedback> getByCustomerId(String customerId) {
        return listOfFeedback.stream()
                .filter(feedback -> customerId.equals(feedback.customerId))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public Optional<Feedback> add(Feedback feedback) {
        if (feedback.customerId == null || !customerService.exists(feedback.customerId)) {
            return Optional.empty();
        }
        listOfFeedback.add(feedback);
        return Optional.of(feedback);
    }

    public Optional<Feedback> update(String id, Feedback updated) {
        Optional<Feedback> found = getById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        if (updated.customerId != null && !customerService.exists(updated.customerId)) {
            return Optional.empty();
        }
        Feedback feedback = found.get();
        feedback.message = updated.message;
        if (updated.customerId != null) {
            feedback.customerId = updated.customerId;
        }
        return Optional.of(feedback);
    }

    public boolean delete(String id) {
        return listOfFeedback.removeIf(feedback -> id.equals(feedback.id));
    }

    public void deleteByCustomerId(String customerId) {
        listOfFeedback.removeIf(feedback -> customerId.equals(feedback.customerId));
    }
}