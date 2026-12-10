package Advanced.JPAOOPSQL.service;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import Advanced.JPAOOPSQL.model.Feedback;
import Advanced.JPAOOPSQL.repository.FeedbackRepository;
import Advanced.JPAOOPSQL.enums.FeedbackType;

import java.util.List;

@Service
public class FeedbackService {

    private static final Logger logger = LoggerFactory.getLogger(FeedbackService.class);

    @Autowired
    private FeedbackRepository feedbackRepository;

    public Feedback addFeedback(Feedback feedback) {

        if (feedback.getCustomer() == null) {
            logger.warn("Cannot add feedback because customer is missing");
            return null;
        }

        logger.info("Adding feedback with type: {}", feedback.getType());
        return feedbackRepository.save(feedback);
    }

    public List<Feedback> getAllFeedback() {
        return feedbackRepository.findAll();
    }

    // get feedback records by type
    public List<Feedback> getFeedbackByType(FeedbackType type) {
        logger.info("Searching feedback by type: {}", type);
        return feedbackRepository.findByType(type);
    }

    // get feedback records by customer name
    public List<Feedback> getFeedbackByCustomerName(String name) {
        logger.info("Searching feedback by customer name: {}", name);
        return feedbackRepository.findByCustomerName(name);
    }

    public Feedback getFeedback(String id) {
        return feedbackRepository.findById(id).orElse(null);
    }

    public Feedback updateFeedback(String id, Feedback updatedFeedback) {

        Feedback foundFeedback = getFeedback(id);

        if (foundFeedback == null) {
            logger.warn("Cannot update feedback because it was not found. ID: {}", id);
            return null;
        }

        foundFeedback.setComment(updatedFeedback.getComment());
        foundFeedback.setType(updatedFeedback.getType());

        logger.info("Updating feedback with ID: {}", id);
        return feedbackRepository.save(foundFeedback);
    }

    public boolean deleteFeedback(String id) {

        Feedback foundFeedback = getFeedback(id);

        if (foundFeedback == null) {
            logger.warn("Cannot delete feedback because it was not found. ID: {}", id);
            return false;
        }

        feedbackRepository.delete(foundFeedback);
        logger.info("Deleted feedback with ID: {}", id);
        return true;
    }

    public void deleteAllFeedback() {
        feedbackRepository.deleteAll();
        logger.info("Deleted all feedback records");
    }
}