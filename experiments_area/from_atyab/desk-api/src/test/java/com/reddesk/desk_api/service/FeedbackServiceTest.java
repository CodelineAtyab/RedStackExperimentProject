package com.reddesk.desk_api.service;

import com.reddesk.desk_api.enums.FeedbackType;
import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {

    private FeedbackService feedbackService;
    private Customer customer;

    @BeforeEach
    void setUp() {
        // Plain `new` does NOT run @PostConstruct, so the store starts empty.
        feedbackService = new FeedbackService();
        customer = new Customer(UUID.randomUUID().toString(), "Mr.Test");
    }

    // ---------- DUMMY DATA ----------

    @Test
    void generateDummyFeedbacks_addsThreeFeedbacks() {
        feedbackService.generateDummyFeedbacks();

        assertEquals(3, feedbackService.getAllFeedbacks().size());
    }

    // ---------- CREATE ----------

    @Test
    void createFeedback_addsToStoreAndReturnsIt() {
        Feedback created = feedbackService.createFeedback("Great app", FeedbackType.PRAISE, customer);

        assertNotNull(created.id);
        assertEquals("Great app", created.comment);
        assertEquals(FeedbackType.PRAISE, created.type);
        assertSame(customer, created.byCustomer);
        assertEquals(1, feedbackService.getAllFeedbacks().size());
    }

    @Test
    void createFeedback_generatesUuidV4Id() {
        Feedback created = feedbackService.createFeedback("uuid check", FeedbackType.COMPLAIN, customer);

        UUID parsed = assertDoesNotThrow(() -> UUID.fromString(created.id));
        assertEquals(4, parsed.version());
        assertEquals(created.id, parsed.toString());
    }

    // ---------- READ ----------

    @Test
    void getAllFeedbacks_returnsEverythingCreated() {
        feedbackService.createFeedback("first", FeedbackType.COMPLAIN, customer);
        feedbackService.createFeedback("second", FeedbackType.PRAISE, customer);

        assertEquals(2, feedbackService.getAllFeedbacks().size());
    }

    @Test
    void getSpecificFeedback_returnsMatchingFeedback() {
        Feedback created = feedbackService.createFeedback("find me", FeedbackType.SUGGESTION, customer);

        Feedback found = feedbackService.getSpecificFeedback(created.id);

        assertSame(created, found);
    }

    @Test
    void getSpecificFeedback_unknownId_throws() {
        String unknownId = UUID.randomUUID().toString();

        assertThrows(NoSuchElementException.class,
                () -> feedbackService.getSpecificFeedback(unknownId));
    }

    // ---------- UPDATE ----------

    @Test
    void updateExistingFeedback_changesCommentAndTypeButKeepsCustomer() {
        Feedback created = feedbackService.createFeedback("old", FeedbackType.COMPLAIN, customer);

        Feedback updated = feedbackService.updateExistingFeedback(created.id, "new", FeedbackType.PRAISE);

        assertEquals(created.id, updated.id);
        assertEquals("new", updated.comment);
        assertEquals(FeedbackType.PRAISE, updated.type);
        assertSame(customer, updated.byCustomer);
    }

    // ---------- DELETE ----------

    @Test
    void deleteExistingFeedback_removesFromStore() {
        Feedback created = feedbackService.createFeedback("bye", FeedbackType.COMPLAIN, customer);

        assertTrue(feedbackService.deleteExistingFeedback(created.id));
        assertTrue(feedbackService.getAllFeedbacks().isEmpty());
    }
}
