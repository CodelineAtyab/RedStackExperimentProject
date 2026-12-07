package com.example.DTO.Service;

import com.example.DTO.Feedback;
import com.example.DTO.Repository.FeedbackRepository;
import com.example.DTO.FeedbackType;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    public Feedback saveFeedback(Feedback feedback) {
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedbacks() {
        return feedbackRepository.findAll();
    }

    public Optional<Feedback> getFeedbackById(String id) {
        return feedbackRepository.findById(id);
    }

    public void deleteFeedback(String id) {
        feedbackRepository.deleteById(id);
    }


    public List<Feedback> getFeedbacksByType(FeedbackType type) {
        return feedbackRepository.findByType(type);
    }

    public List<Feedback> getFeedbacksByCustomerName(String name) {
        return feedbackRepository.findByCustomerName(name);
    }


}