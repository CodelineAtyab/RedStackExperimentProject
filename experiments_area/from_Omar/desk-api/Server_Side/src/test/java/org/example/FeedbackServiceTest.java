package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        feedbackService = new FeedbackService();
    }

    // ---------- CREATE ----------

    @Test
    void createFeedback_validInput_addsFeedbackToList() {
        Feedback created = feedbackService.createFeedback("F1", "Great support", "C1");

        assertNotNull(created);
        assertEquals("F1", created.id());
        assertEquals("Great support", created.message());
        assertEquals("C1", created.customerId());
        assertEquals(1, feedbackService.getAllFeedbacks().size());
    }

    // ---------- READ ----------

    @Test
    void getAllFeedbacks_whenEmpty_returnsEmptyList() {
        List<Feedback> feedbacks = feedbackService.getAllFeedbacks();

        assertNotNull(feedbacks);
        assertTrue(feedbacks.isEmpty());
    }

    @Test
    void getFeedbackById_existingId_returnsSameFeedback() {
        Feedback created = feedbackService.createFeedback("F1", "Great support", "C1");

        Feedback found = feedbackService.getFeedbackById("F1");

        assertSame(created, found);
    }

    @Test
    void getFeedbackById_unknownId_throwsNoSuchElementException() {
        assertThrows(NoSuchElementException.class, () -> feedbackService.getFeedbackById("UNKNOWN"));
    }

    // ---------- UPDATE ----------

    @Test
    void updateFeedback_existingId_updatesMessageAndKeepsCustomerId() {
        feedbackService.createFeedback("F1", "Old message", "C1");

        Feedback updated = feedbackService.updateFeedback("F1", "Updated message");

        assertNotNull(updated);
        assertEquals("F1", updated.id());
        assertEquals("Updated message", updated.message());
        assertEquals("C1", updated.customerId());
    }

    @Test
    void updateFeedback_unknownId_throwsNoSuchElementException() {
        assertThrows(
                NoSuchElementException.class,
                () -> feedbackService.updateFeedback("UNKNOWN", "Updated message")
        );
    }

    // ---------- DELETE ----------

    @Test
    void deleteFeedback_existingId_removesFeedback() {
        feedbackService.createFeedback("F1", "Remove me", "C1");

        assertDoesNotThrow(() -> feedbackService.deleteFeedback("F1"));
        assertTrue(feedbackService.getAllFeedbacks().isEmpty());
    }

    @Test
    void deleteFeedback_unknownId_throwsNoSuchElementException() {
        assertThrows(NoSuchElementException.class, () -> feedbackService.deleteFeedback("UNKNOWN"));
    }
}