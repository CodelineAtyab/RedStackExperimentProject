package com.example.empapi.service;

import com.example.empapi.model.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class FeedbackService {
    private final Map<String, Feedback> feedbacks = new LinkedHashMap<>();
    private int counter = 0;

    public Feedback create(Feedback feedback) {
        counter++;
        feedback.setId("f" + counter);
        feedbacks.put(feedback.getId(), feedback);
        return feedback;
    }

    public List<Feedback> findAll() {
        return new ArrayList<>(feedbacks.values());
    }

    // Returns null when the id does not exist.
    public Feedback findById(String id) {
        return feedbacks.get(id);
    }

    // Returns null when the id does not exist.
    public Feedback update(String id, String text, int rating) {
        Feedback feedback = feedbacks.get(id);
        if (feedback != null) {
            feedback.setText(text);
            feedback.setRating(rating);
        }
        return feedback;
    }

    // Returns false when the id does not exist.
    public boolean delete(String id) {
        return feedbacks.remove(id) != null;
    }

    public void deleteAll() {
        feedbacks.clear();
    }
}
