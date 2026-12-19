package com.example.RestControllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class FeedbackService {
    @Autowired
    private CustomerService customerService;
    private ArrayList<Feedback> listOfFeedback = new ArrayList<>();

    public ArrayList<Feedback> getAll() {
        return listOfFeedback;
    }

    public Optional<Feedback> getById(String id) {
       for(Feedback feedback:listOfFeedback){
           if(feedback.id.equals((id)))
               return Optional.of(feedback);
       }

       return Optional.empty();
    }

    public ArrayList<Feedback> getByCustomerId(String customerId) {

        ArrayList<Feedback>feedbackResult=new ArrayList<>();
        for(Feedback feedback: listOfFeedback){
            if(feedback.customerId.equals(customerId))
                feedbackResult.add(feedback);
        }

        return feedbackResult;

    }

    public Optional<Feedback> add(Feedback feedback) {
        if (feedback.customerId == null || !customerService.exists(feedback.customerId)) {
            return Optional.empty();
        }
        listOfFeedback.add(feedback);
        return Optional.of(feedback);
    }

    public Optional<Feedback> update(String id, Feedback updated) {
        Optional<Feedback> found = getById(id);
        if (found.isEmpty()) {
            return Optional.empty();
        }
        if (updated.customerId != null && !customerService.exists(updated.customerId)) {
            return Optional.empty();
        }
        Feedback feedback = found.get();
        feedback.message = updated.message;
        if (updated.customerId != null) {
            feedback.customerId = updated.customerId;
        }
        return Optional.of(feedback);
    }

    public boolean delete(String id) {
        for(Feedback feedbacks:listOfFeedback){
            if(feedbacks.id.equals(id)) {
                listOfFeedback.remove(feedbacks);
                return true;
            }

        }

        return false;
    }

    public void deleteByCustomerId(String customerId) {

        ArrayList<Feedback>listOfRemovedFeedbacks=new ArrayList<>();

        for(Feedback feedbacks:listOfFeedback){
            if(feedbacks.customerId.equals(customerId))
                listOfRemovedFeedbacks.add(feedbacks);

        }

        for(Feedback feedbacks:listOfRemovedFeedbacks)
            listOfFeedback.remove(feedbacks);
    }

}