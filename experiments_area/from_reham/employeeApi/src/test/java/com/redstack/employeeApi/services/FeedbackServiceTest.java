package com.redstack.employeeApi.services;

import com.redstack.employeeApi.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        feedbackService = new FeedbackService();
    }

    // read
    @Test
    void getFeedbacks_emptyList_returnsEmptyList() {
        assertTrue(feedbackService.getFeedbacks().isEmpty());
    }

    @Test
    void getFeedbackById_unknownId_returnsNull() {
        Feedback result = feedbackService.getFeedbackById("99");
        assertNull(result);
    }

    @Test
    void deleteFeedback_unknownId_returnsFalse() {
        boolean result = feedbackService.deleteFeedback("99");
        assertFalse(result);
    }

    @Test
    void getFeedbackByCustomerId_unknownCustomer_returnsEmptyList() {
        assertTrue(feedbackService.getFeedbackByCustomerId("99").isEmpty());
    }

    @Test
    void deleteFeedbackByCustomerId_noFeedback_doesNotThrow() {
        assertDoesNotThrow(() ->
                feedbackService.deleteFeedbackByCustomerId("99")
        );
    }

}