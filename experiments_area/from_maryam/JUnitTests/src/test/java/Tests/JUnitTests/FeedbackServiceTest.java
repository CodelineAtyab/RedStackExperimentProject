
package Tests.JUnitTests;

import Tests.JUnitTests.model.Feedback;
import Tests.JUnitTests.service.FeedbackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        feedbackService = new FeedbackService();
    }

    @Test
    void getAllFeedback_emptyList_returnsEmptyList() {

        assertNotNull(feedbackService.getAllFeedback());
        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void getFeedback_existingId_returnsFeedback() {

        Feedback feedback = new Feedback();
        feedback.setId("1");

        feedbackService.feedbacks.add(feedback);

        Feedback result = feedbackService.getFeedback("1");

        assertSame(feedback, result);
    }

    @Test
    void getFeedback_unknownId_returnsNull() {

        Feedback result = feedbackService.getFeedback("999");

        assertNull(result);
    }
}
