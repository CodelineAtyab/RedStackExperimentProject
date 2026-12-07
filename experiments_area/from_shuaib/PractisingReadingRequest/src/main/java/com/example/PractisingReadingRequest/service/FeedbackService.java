package com.example.PractisingReadingRequest.service;

import com.example.PractisingReadingRequest.enums.FeedbackType;
import com.example.PractisingReadingRequest.model.Customer;
import com.example.PractisingReadingRequest.model.Feedback;
import com.example.PractisingReadingRequest.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackService {

    private final FeedbackRepository feedbackRepository;

    @Autowired
    public FeedbackService(FeedbackRepository feedbackRepository) {
        this.feedbackRepository = feedbackRepository;
    }

    public Feedback create(Customer customer, String text, FeedbackType type) {
        return feedbackRepository.save(new Feedback(customer, text, type));
    }

    public List<Feedback> findAll() {
        return feedbackRepository.findAll();
    }

    public Feedback findById(String id) {
        return feedbackRepository.findById(id).orElse(null);
    }

    public Feedback update(String id, String text, FeedbackType type) {
        Feedback feedback = feedbackRepository.findById(id).orElse(null);
        if (feedback == null) {
            return null;
        }
        feedback.setText(text);
        feedback.setType(type);
        return feedbackRepository.save(feedback);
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

    public List<Feedback> findByType(FeedbackType type) {
        return feedbackRepository.findAllOfType(type);
    }

    public List<Feedback> findByCustomerName(String name) {
        return feedbackRepository.findAllByCustomerName(name);
    }
}