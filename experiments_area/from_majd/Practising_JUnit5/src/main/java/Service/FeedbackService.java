
package Service;

import com.example.Service.Feedback;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

@Service
public class FeedbackService {

    public ArrayList<Feedback> feedbackList = new ArrayList<>();

    public Feedback createFeedback(Feedback feedback) {
        feedback.id = UUID.randomUUID().toString();

        feedbackList.add(feedback);

        return feedback;
    }

    public Optional<Feedback> getFeedbackById(String id) {
        return feedbackList.stream()
                .filter(feedback -> feedback.id != null && feedback.id.equals(id))
                .findFirst();
    }
}
