
package com.example.Service;

import Service.FeedbackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    public void setUp() {
        feedbackService = new FeedbackService();
    }

    @Test
    public void getFeedbackById_existingId_returnsFeedback() {
        Feedback feedback = new Feedback();
        feedback.id = "1";
        feedback.message = "Great service";

        feedbackService.feedbackList.add(feedback);

        assertTrue(feedbackService.getFeedbackById("1").isPresent());
        assertEquals("Great service",
                feedbackService.getFeedbackById("1").get().message);
    }

    @Test
    public void getFeedbackById_nonExistingId_returnsEmpty() {
        assertTrue(feedbackService.getFeedbackById("999").isEmpty());
    }

    @Test
    public void createFeedback_validFeedback_addsFeedback() {
        Feedback feedback = new Feedback();
        feedback.message = "Great service";

        Feedback result = feedbackService.createFeedback(feedback);

        assertEquals(1, feedbackService.feedbackList.size());
        assertSame(feedback, result);
        assertNotNull(feedback.id);
        assertTrue(feedbackService.getFeedbackById(feedback.id).isPresent());
    }
}
