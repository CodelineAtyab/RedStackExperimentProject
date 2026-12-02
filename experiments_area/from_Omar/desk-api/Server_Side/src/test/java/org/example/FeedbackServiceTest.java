package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {

    private FeedbackService service;

    @BeforeEach
    void setUp() {
        service = new FeedbackService();
    }

    @Test
    void createFeedback_addsAndReturnsFeedback() {
        Feedback created = service.createFeedback("F1", "Great service", "C1", FeedbackType.PRAISE);

        assertNotNull(created);
        assertEquals("F1", created.getId());
        assertEquals("Great service", created.getMessage());
        assertEquals("C1", created.getCustomerId());
        assertEquals(FeedbackType.PRAISE, created.getType());
        assertEquals(1, service.getAllFeedbacks().size());
        assertSame(created, service.getAllFeedbacks().get(0));
    }

    @Test
    void getAllFeedbacks_returnsAllAddedFeedbacks() {
        assertTrue(service.getAllFeedbacks().isEmpty());

        Feedback f1 = service.createFeedback("F1", "Great service", "C1", FeedbackType.PRAISE);
        Feedback f2 = service.createFeedback("F2", "Fast response", "C2", FeedbackType.SUGGESTION);

        List<Feedback> all = service.getAllFeedbacks();
        assertEquals(2, all.size());
        assertTrue(all.contains(f1));
        assertTrue(all.contains(f2));
    }

    @Test
    void getFeedbackById_existingId_returnsFeedback() {
        Feedback created = service.createFeedback("F1", "Great service", "C1", FeedbackType.PRAISE);

        Feedback found = service.getFeedbackById("F1");

        assertSame(created, found);
    }

    @Test
    void getFeedbackById_missingId_throwsException() {
        assertThrows(NoSuchElementException.class, () -> service.getFeedbackById("MISSING"));
    }

    @Test
    void updateFeedback_existingId_updatesMessageAndType() {
        Feedback created = service.createFeedback("F1", "Old message", "C1", FeedbackType.COMPLAIN);

        Feedback updated = service.updateFeedback("F1", "New message", FeedbackType.SUGGESTION);

        assertSame(created, updated);
        assertEquals("New message", updated.getMessage());
        assertEquals(FeedbackType.SUGGESTION, updated.getType());
        assertEquals("New message", service.getFeedbackById("F1").getMessage());
        assertEquals(FeedbackType.SUGGESTION, service.getFeedbackById("F1").getType());
    }

    @Test
    void updateFeedback_missingId_throwsException() {
        assertThrows(NoSuchElementException.class, () -> service.updateFeedback("MISSING", "New message", FeedbackType.PRAISE));
    }

    @Test
    void deleteFeedback_existingId_removesFeedback() {
        service.createFeedback("F1", "Great service", "C1", FeedbackType.PRAISE);

        service.deleteFeedback("F1");

        assertTrue(service.getAllFeedbacks().isEmpty());
        assertThrows(NoSuchElementException.class, () -> service.getFeedbackById("F1"));
    }

    @Test
    void deleteFeedback_missingId_throwsException() {
        assertThrows(NoSuchElementException.class, () -> service.deleteFeedback("MISSING"));
    }
}