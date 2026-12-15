package com.redstack.serviceunittests.service;

import com.redstack.serviceunittests.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        feedbackService = new FeedbackService();
    }

    // ---------- READ ----------

    @Test
    void getAllFeedback_emptyList_returnsEmptyList() {

        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void getFeedbackById_existingId_returnsFeedback() {

        Feedback feedback = new Feedback("1", "Good service", "c1");

        feedbackService.getAllFeedback().add(feedback);

        Feedback result = feedbackService.getFeedbackById("1");

        assertNotNull(result);
        assertEquals("Good service", result.getMessage());
    }

    @Test
    void getFeedbackById_unknownId_returnsNull() {

        Feedback result = feedbackService.getFeedbackById("99");

        assertNull(result);
    }
}
