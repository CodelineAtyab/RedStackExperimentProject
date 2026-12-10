package com.example.empapi.service;

import com.example.empapi.enums.FeedbackType;
import com.example.empapi.model.Feedback;
import com.example.empapi.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    public Feedback create(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> findAll() {
        return feedbackRepository.findAll();
    }

    public Feedback findById(String id) {
        return feedbackRepository.findById(id).orElse(null);
    }

    public List<Feedback> findByType(FeedbackType type) {
        return feedbackRepository.findByType(type);
    }

    public List<Feedback> findByCustomerName(String name) {
        return feedbackRepository.findByCustomerName(name);
    }

    public Feedback update(String id, String text, int rating, FeedbackType type) {
        Feedback feedback = feedbackRepository.findById(id).orElse(null);
        if (feedback != null) {
            feedback.setText(text);
            feedback.setRating(rating);
            feedback.setType(type);
            feedbackRepository.save(feedback);
        }
        return feedback;
    }

    public boolean delete(String id) {
        if (!feedbackRepository.existsById(id)) {
            return false;
        }
        feedbackRepository.deleteById(id);
        return true;
    }

    public void deleteAll() {
        feedbackRepository.deleteAll();
    }
}