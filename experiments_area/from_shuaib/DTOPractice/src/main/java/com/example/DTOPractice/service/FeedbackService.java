package com.example.DTOPractice.service;

import com.example.DTOPractice.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class FeedbackService {
    private final Map<String, Feedback> feedbacks = new HashMap<>();
    private int counter = 0;

    public Feedback create(String customerId, String text) {
        counter++;
        Feedback feedback = new Feedback("f" + counter, customerId, text);
        feedbacks.put(feedback.getId(), feedback);
        return feedback;
    }

    public Feedback findById(String id) {
        return feedbacks.get(id);
    }
}