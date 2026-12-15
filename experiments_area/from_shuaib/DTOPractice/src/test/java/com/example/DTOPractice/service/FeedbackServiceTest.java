package com.example.DTOPractice.service;

import com.example.DTOPractice.enums.FeedbackType;
import com.example.DTOPractice.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        feedbackService = new FeedbackService();
    }


    @Test
    void create_validInput_storesCustomerIdTextAndType() {
        Feedback feedback = feedbackService.create("c1", "Great service", FeedbackType.PRAISE);

        assertNotNull(feedback);
        assertEquals("c1", feedback.getCustomerId());
        assertEquals("Great service", feedback.getText());
        assertEquals(FeedbackType.PRAISE, feedback.getType());
    }

    @Test
    void create_firstFeedback_getsIdF1() {
        Feedback feedback = feedbackService.create("c1", "Great service", FeedbackType.PRAISE);

        assertEquals("f1", feedback.getId());
    }

    @Test
    void create_secondFeedback_getsIdF2() {
        feedbackService.create("c1", "Great service", FeedbackType.PRAISE);
        Feedback second = feedbackService.create("c1", "Fast reply", FeedbackType.PRAISE);

        assertEquals("f2", second.getId());
    }


    @Test
    void findAll_noFeedback_returnsEmptyList() {
        List<Feedback> all = feedbackService.findAll();

        assertTrue(all.isEmpty());
    }

    @Test
    void findAll_twoFeedbacks_returnsBoth() {
        feedbackService.create("c1", "Great service", FeedbackType.PRAISE);
        feedbackService.create("c2", "Slow reply", FeedbackType.COMPLAIN);

        assertEquals(2, feedbackService.findAll().size());
    }


    @Test
    void findById_existingId_returnsSameObject() {
        Feedback created = feedbackService.create("c1", "Great service", FeedbackType.PRAISE);

        Feedback found = feedbackService.findById("f1");

        assertSame(created, found);
    }

    @Test
    void findById_twoFeedbacks_returnsTheRightOne() {
        feedbackService.create("c1", "Great service", FeedbackType.PRAISE);
        feedbackService.create("c2", "Slow reply", FeedbackType.COMPLAIN);

        Feedback found = feedbackService.findById("f2");

        assertEquals("Slow reply", found.getText());
    }

    @Test
    void findById_unknownId_returnsNull() {
        assertNull(feedbackService.findById("zzz"));
    }


    @Test
    void update_existingId_changesTextAndType() {
        Feedback created = feedbackService.create("c1", "old", FeedbackType.COMPLAIN);

        Feedback updated = feedbackService.update("f1", "new", FeedbackType.PRAISE);

        assertSame(created, updated);
        assertEquals("f1", updated.getId());
        assertEquals("new", updated.getText());
        assertEquals(FeedbackType.PRAISE, updated.getType());
        assertEquals("c1", updated.getCustomerId());
    }

    @Test
    void update_unknownId_returnsNull() {
        assertNull(feedbackService.update("zzz", "new", FeedbackType.PRAISE));
    }


    @Test
    void delete_existingId_returnsTrueAndRemovesIt() {
        feedbackService.create("c1", "Great service", FeedbackType.PRAISE);

        assertTrue(feedbackService.delete("f1"));
        assertNull(feedbackService.findById("f1"));
    }

    @Test
    void delete_unknownId_returnsFalse() {
        assertFalse(feedbackService.delete("zzz"));
    }

    @Test
    void deleteAll_withFeedbacks_emptiesTheList() {
        feedbackService.create("c1", "Great service", FeedbackType.PRAISE);
        feedbackService.create("c2", "Slow reply", FeedbackType.COMPLAIN);

        feedbackService.deleteAll();

        assertTrue(feedbackService.findAll().isEmpty());
    }

    @Test
    void deleteAll_emptyService_doesNotThrow() {
        assertDoesNotThrow(() -> feedbackService.deleteAll());
    }
}