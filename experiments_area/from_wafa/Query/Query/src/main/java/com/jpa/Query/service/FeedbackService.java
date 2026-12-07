package com.jpa.Query.service;

import com.jpa.Query.dto.FeedbackRequest;
import com.jpa.Query.dto.FeedbackResponse;
import com.jpa.Query.enums.FeedbackType;
import com.jpa.Query.model.Customer;
import com.jpa.Query.model.Feedback;
import com.jpa.Query.repository.CustomerRepository;
import com.jpa.Query.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    @Autowired
    private CustomerRepository customerRepository;

    public boolean feedbackExists(String id) {

        if (id == null) {
            return false;
        }

        Feedback foundFeedback = feedbackRepository.findById(id)
                .orElse(null);

        return foundFeedback != null;
    }

    public List<FeedbackResponse> getAllFeedback() {

        List<FeedbackResponse> responses = feedbackRepository.findAll().stream()
                .map(feedback -> new FeedbackResponse(feedback.getCustomer().getId(), feedback.getMessage())
                        .setFeedbackId(feedback.getId())
                        .setType(feedback.getType())
                        .setStatus("Success"))
                .toList();

        return responses;
    }

    public List<FeedbackResponse> getFeedbackByType(FeedbackType type) {

        List<FeedbackResponse> responses = feedbackRepository.getFeedbackByType(type).stream()
                .map(feedback -> new FeedbackResponse(feedback.getCustomer().getId(), feedback.getMessage())
                        .setFeedbackId(feedback.getId())
                        .setType(feedback.getType())
                        .setStatus("Success"))
                .toList();

        return responses;
    }

    public List<FeedbackResponse> getFeedbackByCustomerName(String name) {

        List<FeedbackResponse> responses = feedbackRepository.getFeedbackByCustomerName(name).stream()
                .map(feedback -> new FeedbackResponse(feedback.getCustomer().getId(), feedback.getMessage())
                        .setFeedbackId(feedback.getId())
                        .setType(feedback.getType())
                        .setStatus("Success"))
                .toList();

        return responses;
    }

    public FeedbackResponse getFeedback(String id) {

        Feedback foundFeedback = feedbackRepository.findById(id)
                .orElse(null);

        if (foundFeedback != null) {

            FeedbackResponse response = new FeedbackResponse(foundFeedback.getCustomer().getId(), foundFeedback.getMessage())
                    .setFeedbackId(foundFeedback.getId())
                    .setType(foundFeedback.getType())
                    .setStatus("Success");

            return response;
        }

        return null;
    }

    public FeedbackResponse addFeedback(String customerId, FeedbackRequest request) {

        Customer customer = customerRepository.findById(customerId)
                .orElse(null);

        if (customer == null) {
            return null;
        }

        Feedback feedback = new Feedback(request.message, request.type, customer);

        feedbackRepository.save(feedback);

        FeedbackResponse response = new FeedbackResponse(feedback.getCustomer().getId(), feedback.getMessage())
                .setFeedbackId(feedback.getId())
                .setType(feedback.getType())
                .setStatus("Created");

        return response;
    }

    public FeedbackResponse updateFeedback(String id, FeedbackRequest request) {

        Feedback foundFeedback = feedbackRepository.findById(id)
                .orElse(null);

        if (foundFeedback != null) {

            foundFeedback.setMessage(request.message);
            foundFeedback.setType(request.type);

            feedbackRepository.save(foundFeedback);

            FeedbackResponse response = new FeedbackResponse(foundFeedback.getCustomer().getId(), foundFeedback.getMessage())
                    .setFeedbackId(foundFeedback.getId())
                    .setType(foundFeedback.getType())
                    .setStatus("Feedback updated");

            return response;
        }

        return null;
    }

    public FeedbackResponse deleteFeedback(String id) {

        Feedback foundFeedback = feedbackRepository.findById(id)
                .orElse(null);

        if (foundFeedback != null) {

            feedbackRepository.deleteById(id);

            FeedbackResponse response = new FeedbackResponse(foundFeedback.getCustomer().getId(), foundFeedback.getMessage())
                    .setFeedbackId(foundFeedback.getId())
                    .setType(foundFeedback.getType())
                    .setStatus("Feedback deleted");

            return response;
        }

        return null;
    }

    public FeedbackResponse deleteAllFeedback() {

        feedbackRepository.deleteAll();

        FeedbackResponse response = new FeedbackResponse(null, null)
                .setStatus("All feedbacks deleted");

        return response;
    }

    public void deleteFeedbackForCustomer(String customerId) {

        for (Feedback feedback : feedbackRepository.findAll()) {

            if (customerId.equals(feedback.getCustomer().getId())) {

                feedbackRepository.deleteById(feedback.getId());
            }
        }
    }
}