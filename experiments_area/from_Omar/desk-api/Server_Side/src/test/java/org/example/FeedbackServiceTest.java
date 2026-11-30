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
        Feedback created = service.createFeedback("F1", "Great service", "C1");

        assertNotNull(created);
        assertEquals("F1", created.getId());
        assertEquals("Great service", created.getMessage());
        assertEquals("C1", created.getCustomerId());
        assertEquals(1, service.getAllFeedbacks().size());
        assertSame(created, service.getAllFeedbacks().get(0));
    }

    @Test
    void getAllFeedbacks_returnsAllAddedFeedbacks() {
        assertTrue(service.getAllFeedbacks().isEmpty());

        Feedback f1 = service.createFeedback("F1", "Great service", "C1");
        Feedback f2 = service.createFeedback("F2", "Fast response", "C2");

        List<Feedback> all = service.getAllFeedbacks();
        assertEquals(2, all.size());
        assertTrue(all.contains(f1));
        assertTrue(all.contains(f2));
    }

    @Test
    void getFeedbackById_existingId_returnsFeedback() {
        Feedback created = service.createFeedback("F1", "Great service", "C1");

        Feedback found = service.getFeedbackById("F1");

        assertSame(created, found);
    }

    @Test
    void getFeedbackById_missingId_throwsException() {
        assertThrows(NoSuchElementException.class, () -> service.getFeedbackById("MISSING"));
    }

    @Test
    void updateFeedback_existingId_updatesMessage() {
        Feedback created = service.createFeedback("F1", "Old message", "C1");

        Feedback updated = service.updateFeedback("F1", "New message");

        assertSame(created, updated);
        assertEquals("New message", updated.getMessage());
        assertEquals("New message", service.getFeedbackById("F1").getMessage());
    }

    @Test
    void updateFeedback_missingId_throwsException() {
        assertThrows(NoSuchElementException.class, () -> service.updateFeedback("MISSING", "New message"));
    }

    @Test
    void deleteFeedback_existingId_removesFeedback() {
        service.createFeedback("F1", "Great service", "C1");

        service.deleteFeedback("F1");

        assertTrue(service.getAllFeedbacks().isEmpty());
        assertThrows(NoSuchElementException.class, () -> service.getFeedbackById("F1"));
    }

    @Test
    void deleteFeedback_missingId_throwsException() {
        assertThrows(NoSuchElementException.class, () -> service.deleteFeedback("MISSING"));
    }
}