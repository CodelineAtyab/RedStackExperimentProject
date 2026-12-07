
package JPA.SwaggerOracle.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import JPA.SwaggerOracle.model.Feedback;
import JPA.SwaggerOracle.repository.FeedbackRepository;

import java.util.List;

@Service
public class FeedbackService {

    @Autowired
    private FeedbackRepository feedbackRepository;

    public Feedback addFeedback(Feedback feedback) {

        if (feedback.getCustomer() == null) {
            return null;
        }

        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    public Feedback getFeedback(String id) {
        return feedbackRepository.findById(id).orElse(null);
    }

    public Feedback updateFeedback(String id, Feedback updatedFeedback) {

        Feedback foundFeedback = getFeedback(id);

        if (foundFeedback == null) {
            return null;
        }

        foundFeedback.setComment(updatedFeedback.getComment());
        foundFeedback.setType(updatedFeedback.getType());

        return feedbackRepository.save(foundFeedback);
    }

    public boolean deleteFeedback(String id) {

        Feedback foundFeedback = getFeedback(id);

        if (foundFeedback == null) {
            return false;
        }

        feedbackRepository.delete(foundFeedback);
        return true;
    }

    public void deleteAllFeedback() {
        feedbackRepository.deleteAll();
    }
}
