package com.example.PractisingReadingRequest.service;

import com.example.PractisingReadingRequest.enums.FeedbackType;
import com.example.PractisingReadingRequest.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeedbackService {
    private final Map<String, Feedback> feedbacks = new LinkedHashMap<>();
    private int counter = 0;

    public Feedback create(String customerId, String text, FeedbackType type) {
        counter++;
        Feedback feedback = new Feedback("f" + counter, customerId, text, type);
        feedbacks.put(feedback.getId(), feedback);
        return feedback;
    }

    public List<Feedback> findAll() {
        return new ArrayList<>(feedbacks.values());
    }

    public Feedback findById(String id) {
        return feedbacks.get(id);
    }

    public Feedback update(String id, String text, FeedbackType type) {
        Feedback feedback = feedbacks.get(id);
        if (feedback == null) {
            return null;
        }
        feedback.setText(text);
        feedback.setType(type);
        return feedback;
    }

    public boolean delete(String id) {
        return feedbacks.remove(id) != null;
    }

    public void deleteAll() {
        feedbacks.clear();
    }
}