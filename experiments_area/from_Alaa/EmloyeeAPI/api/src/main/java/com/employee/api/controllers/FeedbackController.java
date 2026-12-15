package com.employee.api.controllers;

import com.employee.api.models.Feedback;
import com.employee.api.services.FeedbackService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;

@RestController
@RequestMapping(path = "/feedback")
public class FeedbackController {

    //Dependency Injection
    private final CustomerController customerController;
    private final FeedbackService feedbackService;

    public FeedbackController(CustomerController customerController, FeedbackService feedbackService) {
        this.customerController = customerController;
        this.feedbackService = feedbackService;
    }

    // Create feedback
    @PostMapping
    public Feedback addFeedback(@RequestBody Feedback newFeedback) {
        customerController.getSpecificCustomer(newFeedback.customerId);
        return feedbackService.addFeedback(newFeedback);
    }

    // Get all feedback
    @GetMapping
    public ArrayList<Feedback> getAllFeedback() {
        return feedbackService.getAllFeedback();
    }

    // Get feedback by ID
    @GetMapping(path = "/{id}")
    public Feedback getSpecificFeedback(@PathVariable String id) {
        return feedbackService.getAllFeedback().stream()
                .filter(currFeedback -> currFeedback.id.equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Feedback not found"));
    }

    // Update feedback
    @PutMapping(path = "/{id}")
    public Feedback updateFeedback(@PathVariable String id, @RequestBody Feedback updatedFeedback) {
        Feedback foundFeedback = getSpecificFeedback(id);
        customerController.getSpecificCustomer(updatedFeedback.customerId);
        foundFeedback.message = updatedFeedback.message;
        foundFeedback.customerId = updatedFeedback.customerId;
        return foundFeedback;
    }

    // Delete feedback
    @DeleteMapping(path = "/{id}")
    public Feedback deleteFeedback(@PathVariable String id) {
        Feedback foundFeedback = getSpecificFeedback(id);
        feedbackService.deleteFeedback(foundFeedback);
        return foundFeedback;
    }
}