package com.reddesk.desk_api.service;

import com.reddesk.desk_api.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        feedbackService = new FeedbackService();
    }

    // ---------- CREATE ----------

    @Test
    void createFeedback_addsToStoreAndReturnsIt() {
        Feedback created = feedbackService.createFeedback("Great app", "PRAISE");

        assertNotNull(created.id);
        assertEquals("Great app", created.comment);
        assertEquals("PRAISE", created.type);
        assertEquals(1, feedbackService.getAllFeedbacks().size());
    }

    @Test
    void createFeedback_generatesUuidV4Id() {
        Feedback created = feedbackService.createFeedback("uuid check", "BUG");

        UUID parsed = assertDoesNotThrow(() -> UUID.fromString(created.id));
        assertEquals(4, parsed.version());
        assertEquals(created.id, parsed.toString());
    }

    // ---------- READ ----------

    @Test
    void getAllFeedbacks_returnsEverythingCreated() {
        feedbackService.createFeedback("first", "BUG");
        feedbackService.createFeedback("second", "PRAISE");

        assertEquals(2, feedbackService.getAllFeedbacks().size());
    }

    @Test
    void getSpecificFeedback_returnsMatchingFeedback() {
        Feedback created = feedbackService.createFeedback("find me", "BUG");

        Feedback found = feedbackService.getSpecificFeedback(created.id);

        assertSame(created, found);
    }

    @Test
    void getSpecificFeedback_unknownId_throws() {
        assertThrows(NoSuchElementException.class,
                () -> feedbackService.getSpecificFeedback("nope"));
    }

    // ---------- UPDATE ----------

    @Test
    void updateExistingFeedback_changesCommentAndType() {
        Feedback created = feedbackService.createFeedback("old", "BUG");

        Feedback updated = feedbackService.updateExistingFeedback(created.id, "new", "PRAISE");

        assertEquals(created.id, updated.id);
        assertEquals("new", updated.comment);
        assertEquals("PRAISE", updated.type);
    }

    // ---------- DELETE ----------

    @Test
    void deleteExistingFeedback_removesFromStore() {
        Feedback created = feedbackService.createFeedback("bye", "BUG");

        assertTrue(feedbackService.deleteExistingFeedback(created.id));
        assertTrue(feedbackService.getAllFeedbacks().isEmpty());
    }
}
