package com.example.empapi.service;

import com.example.empapi.enums.FeedbackType;
import com.example.empapi.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        // plain new, no Spring: every test starts with an empty service
        feedbackService = new FeedbackService();
    }

    // ---------- CREATE ----------

    @Test
    void create_firstFeedback_assignsIdF1() {
        Feedback saved = feedbackService.create(new Feedback("c1", "Great service", 5, FeedbackType.PRAISE));

        assertNotNull(saved.getId());
        assertEquals("f1", saved.getId());
    }

    @Test
    void create_twoFeedbacks_assignDifferentIds() {
        Feedback first = feedbackService.create(new Feedback("c1", "Great", 5, FeedbackType.PRAISE));
        Feedback second = feedbackService.create(new Feedback("c1", "Slow", 2, FeedbackType.PRAISE));

        assertEquals("f1", first.getId());
        assertEquals("f2", second.getId());
    }

    @Test
    void create_feedback_keepsCustomerIdTextAndRating() {
        Feedback saved = feedbackService.create(new Feedback("c1", "Great service", 5, FeedbackType.PRAISE));

        assertEquals("c1", saved.getCustomerId());
        assertEquals("Great service", saved.getText());
        assertEquals(5, saved.getRating());
    }

    @Test
    void create_newFeedback_isNotReviewedYet() {
        Feedback saved = feedbackService.create(new Feedback("c1", "Great service", 5, FeedbackType.PRAISE));

        assertFalse(saved.isReviewed());
    }

    // ---------- READ ONE ----------

    @Test
    void findById_existingId_returnsTheSameObject() {
        Feedback saved = feedbackService.create(new Feedback("c1", "Great service", 5, FeedbackType.PRAISE));

        Feedback found = feedbackService.findById("f1");

        assertSame(saved, found);
    }

    @Test
    void findById_unknownId_returnsNull() {
        Feedback found = feedbackService.findById("zz");

        assertNull(found);
    }
}
