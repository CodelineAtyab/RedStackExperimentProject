package com.example.empapi.service;

import com.example.empapi.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class FeedbackService {
    private final Map<String, Feedback> feedbacks = new HashMap<>();
    private int counter = 0;

    public Feedback create(Feedback feedback) {
        counter++;
        feedback.setId("f" + counter);
        feedbacks.put(feedback.getId(), feedback);
        return feedback;
    }

    public Feedback findById(String id) {
        return feedbacks.get(id);
    }
}
