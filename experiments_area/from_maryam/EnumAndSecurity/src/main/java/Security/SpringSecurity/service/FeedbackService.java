package Security.SpringSecurity.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import Security.SpringSecurity.model.Customer;
import Security.SpringSecurity.model.Feedback;

import java.util.ArrayList;
import java.util.List;

@Service
public class FeedbackService {

    public List<Feedback> feedbacks = new ArrayList<>();
    private int nextId = 1;

    @Autowired
    private CustomerService customerService;

    public Feedback addFeedback(Feedback feedback) {

        Customer foundCustomer = customerService.getCustomer(feedback.getBelongsToId());

        if (foundCustomer == null) {
            return null;
        }

        feedback.setId(String.valueOf(nextId));
        nextId++;

        feedbacks.add(feedback);
        return feedback;
    }

    public List<Feedback> getAllFeedback() {
        return feedbacks;
    }

    public Feedback getFeedback(String id) {

        Feedback foundFeedback = feedbacks.stream().filter((currFeedback) -> {
            return currFeedback.getId().equals(id);
        }).findFirst().orElse(null);

        return foundFeedback;
    }

    public Feedback updateFeedback(String id, Feedback updatedFeedback) {

        Feedback foundFeedback = getFeedback(id);

        if (foundFeedback == null) {
            return null;
        }

        foundFeedback.setComment(updatedFeedback.getComment());
        foundFeedback.setType(updatedFeedback.getType());

        return foundFeedback;
    }

    public boolean deleteFeedback(String id) {

        Feedback foundFeedback = getFeedback(id);

        if (foundFeedback == null) {
            return false;
        }

        feedbacks.remove(foundFeedback);
        return true;
    }

    public void deleteAllFeedback() {
        feedbacks.clear();
    }
}

