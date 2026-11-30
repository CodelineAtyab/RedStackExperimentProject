package com.reddesk.desk_api.service;

import com.reddesk.desk_api.enums.FeedbackType;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FeedbackService {
    private final List<Feedback> feedbackStore = new ArrayList<>();

    @PostConstruct
    public void generateDummyFeedbacks() {
        Customer customerOne = new Customer("89783ec5-7ed6-4d5c-88b1-115c02f4629a", "Mr.A");
        Customer customerTwo = new Customer("cb42d0bc-ab38-464e-8aca-d0c195acb5fb", "Mr.B");
        feedbackStore.add(new Feedback("This is amazing !!!", FeedbackType.PRAISE, customerOne));
        feedbackStore.add(new Feedback("This is so average", FeedbackType.COMPLAIN, customerTwo));
        feedbackStore.add(new Feedback("Time should be calculated as part of planning!", FeedbackType.SUGGESTION, customerTwo));
    }

    public List<Feedback> getAllFeedbacks() { return feedbackStore; }
    public Feedback getSpecificFeedback(String id) {
        Feedback feedbackObjFound = feedbackStore.stream().filter((currFeedback) -> {
            return currFeedback.id.equals(id);
        }).findFirst().get();

        return feedbackObjFound;
    }

    public Feedback createFeedback(String comment, FeedbackType type, Customer givenBy) {
        Feedback feedbackToAdd = new Feedback(comment, type, givenBy);
        feedbackStore.add(feedbackToAdd);
        return feedbackToAdd;
    }

    public Feedback updateExistingFeedback(String id, String comment, FeedbackType type) {
        Feedback feedbackObjFound = getSpecificFeedback(id);
        feedbackObjFound.comment = comment;
        feedbackObjFound.type = type;
        return feedbackObjFound;
    }

    public boolean deleteExistingFeedback(String id) {
        Feedback feedbackObjFound = getSpecificFeedback(id);
        feedbackStore.remove(feedbackObjFound);
        return true;
    }
}
