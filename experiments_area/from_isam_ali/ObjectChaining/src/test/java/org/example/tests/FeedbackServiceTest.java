package org.example.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.example.Feedback;
import org.example.enums.FeedbackType;
import org.example.services.FeedbackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        // plain new: Spring does not run, so the @Autowired CustomerService stays null.
        // That is why customerExists(...) is NOT tested here (see NOTES.md).
        feedbackService = new FeedbackService();
    }

    // ---------- CREATE ----------

    @Test
    void create_newFeedback_addsToList() {
        feedbackService.create(new Feedback("f1", "Great service", FeedbackType.PRAISE, "c1"));

        assertEquals(1, feedbackService.getAll().size());
    }

    @Test
    void create_newFeedback_returnsSameObject() {
        Feedback feedback = new Feedback("f1", "Great service", FeedbackType.PRAISE, "c1");

        Feedback result = feedbackService.create(feedback);

        assertSame(feedback, result);
    }

    @Test
    void create_newFeedback_keepsTheType() {
        Feedback result = feedbackService.create(new Feedback("f1", "Too slow", FeedbackType.COMPLAIN, "c1"));

        assertEquals(FeedbackType.COMPLAIN, result.getType());
    }

    // ---------- READ ALL ----------

    @Test
    void getAll_noFeedback_returnsEmptyList() {
        assertTrue(feedbackService.getAll().isEmpty());
    }

    // ---------- READ ONE ----------

    @Test
    void getOne_existingId_returnsFeedback() {
        Feedback feedback = feedbackService.create(new Feedback("f1", "Great service", FeedbackType.PRAISE, "c1"));

        Optional<Feedback> result = feedbackService.getOne("f1");

        assertTrue(result.isPresent());
        assertSame(feedback, result.get());
    }

    @Test
    void getOne_unknownId_returnsEmpty() {
        feedbackService.create(new Feedback("f1", "Great service", FeedbackType.PRAISE, "c1"));

        assertTrue(feedbackService.getOne("99").isEmpty());
    }

    // ---------- READ BY CUSTOMER ----------

    @Test
    void getByCustomerId_twoCustomers_returnsOnlyThatCustomersFeedback() {
        feedbackService.create(new Feedback("f1", "Great", FeedbackType.PRAISE, "c1"));
        feedbackService.create(new Feedback("f2", "Slow", FeedbackType.COMPLAIN, "c2"));
        feedbackService.create(new Feedback("f3", "Thanks", FeedbackType.PRAISE, "c1"));

        List<Feedback> result = feedbackService.getByCustomerId("c1");

        assertEquals(2, result.size());
        assertEquals("f1", result.get(0).getId());
        assertEquals("f3", result.get(1).getId());
    }

    @Test
    void getByCustomerId_noFeedbackForCustomer_returnsEmptyList() {
        feedbackService.create(new Feedback("f1", "Great", FeedbackType.PRAISE, "c1"));

        assertTrue(feedbackService.getByCustomerId("c99").isEmpty());
    }

    // ---------- UPDATE ----------

    @Test
    void update_existingId_replacesMessageAndCustomer() {
        feedbackService.create(new Feedback("f1", "old", FeedbackType.PRAISE, "c1"));

        Optional<Feedback> result = feedbackService.update("f1", new Feedback(null, "new", FeedbackType.PRAISE, "c2"));

        assertTrue(result.isPresent());
        assertEquals("f1", result.get().getId());
        assertEquals("new", result.get().getMessage());
        assertEquals("c2", result.get().getCustomerId());
    }

    @Test
    void update_existingId_replacesTheType() {
        feedbackService.create(new Feedback("f1", "old", FeedbackType.COMPLAIN, "c1"));

        Optional<Feedback> result = feedbackService.update("f1", new Feedback(null, "new", FeedbackType.PRAISE, "c1"));

        assertEquals(FeedbackType.PRAISE, result.get().getType());
    }

    @Test
    void update_unknownId_returnsEmpty() {
        feedbackService.create(new Feedback("f1", "old", FeedbackType.PRAISE, "c1"));

        Optional<Feedback> result = feedbackService.update("99", new Feedback(null, "new", FeedbackType.PRAISE, "c1"));

        assertTrue(result.isEmpty());
    }

    // ---------- DELETE ----------

    @Test
    void deleteOne_existingId_returnsTrueAndRemoves() {
        feedbackService.create(new Feedback("f1", "Great", FeedbackType.PRAISE, "c1"));

        boolean deleted = feedbackService.deleteOne("f1");

        assertTrue(deleted);
        assertTrue(feedbackService.getAll().isEmpty());
    }

    @Test
    void deleteOne_unknownId_returnsFalse() {
        feedbackService.create(new Feedback("f1", "Great", FeedbackType.PRAISE, "c1"));

        boolean deleted = feedbackService.deleteOne("99");

        assertFalse(deleted);
        assertEquals(1, feedbackService.getAll().size());
    }
}