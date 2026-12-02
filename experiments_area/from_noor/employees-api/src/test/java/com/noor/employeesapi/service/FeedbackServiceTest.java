package com.noor.employeesapi.service;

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
        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void getFeedbackById_unknownId_returnsNull() {
        assertEquals(null, feedbackService.getFeedbackById("99"));
    }

    @Test
    void deleteFeedback_unknownId_returnsFalse() {
        assertEquals(false, feedbackService.deleteFeedback("99"));
    }
}