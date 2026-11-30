package com.example.DTOPractice.service;

import com.example.DTOPractice.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        feedbackService = new FeedbackService();
    }


    @Test
    void create_validInput_storesCustomerIdAndText() {
        Feedback feedback = feedbackService.create("c1", "Great service");

        assertNotNull(feedback);
        assertEquals("c1", feedback.getCustomerId());
        assertEquals("Great service", feedback.getText());
    }

    @Test
    void create_firstFeedback_getsIdF1() {
        Feedback feedback = feedbackService.create("c1", "Great service");

        assertEquals("f1", feedback.getId());
    }

    @Test
    void create_secondFeedback_getsIdF2() {
        feedbackService.create("c1", "Great service");
        Feedback second = feedbackService.create("c1", "Fast reply");

        assertEquals("f2", second.getId());
    }


    @Test
    void findById_existingId_returnsSameObject() {
        Feedback created = feedbackService.create("c1", "Great service");

        Feedback found = feedbackService.findById("f1");

        assertSame(created, found);
    }

    @Test
    void findById_twoFeedbacks_returnsTheRightOne() {
        feedbackService.create("c1", "Great service");
        feedbackService.create("c2", "Slow reply");

        Feedback found = feedbackService.findById("f2");

        assertEquals("Slow reply", found.getText());
    }

    @Test
    void findById_unknownId_returnsNull() {
        assertNull(feedbackService.findById("zzz"));
    }
}