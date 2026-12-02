package com.SpringCustomer.feedback.services;

import com.SpringCustomer.feedback.models.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional; //helps handeling missing values

@Service
public class FeedbackService {

    private final ArrayList<Feedback> listOfFeedback = new ArrayList<>();

    // Get all feedback
    public ArrayList<Feedback> getAllFeedback() {
        return listOfFeedback;
    }

    // Get specific feedback by ID
    public Feedback getSpecificFeedback(String id) {
        Optional<Feedback> firstFeedbackResource = listOfFeedback.stream()
                .filter(currFeedback -> id.equals(currFeedback.getId()))
                .findFirst();
        return firstFeedbackResource.orElse(null);
    }

    private int nextId =  1;
    // Register new feedback
    public Feedback registerFeedback(Feedback incomingFeedbackObj) {
        String id = "fd-" +nextId;
        nextId++;
        incomingFeedbackObj.setId(id);
        listOfFeedback.add(incomingFeedbackObj);
        return incomingFeedbackObj;
    }

    // Update existing feedback
    public Feedback updateExistingFeedback(String id, Feedback incomingFeedbackObj) {
        Feedback existingFeedback = getSpecificFeedback(id);
        if (existingFeedback != null) {
            existingFeedback.setMessage(incomingFeedbackObj.getMessage());
        }
        return existingFeedback;
    }

    // Delete specific feedback
    public Boolean deleteSpecific(String id) {
        Feedback existingFeedback = getSpecificFeedback(id);
        if (existingFeedback == null) {
            return false;
        }
        listOfFeedback.remove(existingFeedback);
        return true;
    }

    // Delete all feedback
    public Boolean deleteAll() {
        listOfFeedback.clear();
        return true;
    }
}