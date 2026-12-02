package com.SpringCustomer.feedback.services;

import com.SpringCustomer.feedback.models.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        feedbackService = new FeedbackService();
    }

    // ---------- CREATE ----------

    @Test
    void registerFeedback_validFeedback_addsToList() {

        // Arrange
        Feedback feedback = new Feedback(null, "Sara", "Great service");

        // Act
        Feedback registeredFeedback = feedbackService.registerFeedback(feedback);

        // Assert
        assertNotNull(registeredFeedback);
        assertEquals("Sara", registeredFeedback.getName());
        assertEquals("Great service", registeredFeedback.getMessage());
        assertSame(feedback, registeredFeedback);
        assertEquals(1, feedbackService.getAllFeedback().size());
    }

    @Test
    void registerFeedback_multipleFeedbacks_generatesUniqueIds() {

        // Arrange
        Feedback firstFeedback = new Feedback(null, "Sara", "Great service");
        Feedback secondFeedback = new Feedback(null, "Ahmed", "Good experience");

        // Act
        feedbackService.registerFeedback(firstFeedback);
        feedbackService.registerFeedback(secondFeedback);

        // Assert
        assertEquals("fd-1", firstFeedback.getId());
        assertEquals("fd-2", secondFeedback.getId());
    }

    // ---------- READ ----------

    @Test
    void getAllFeedback_twoFeedbacks_returnsBoth() {

        // Arrange
        feedbackService.registerFeedback(
                new Feedback(null, "Sara", "Great service")
        );

        feedbackService.registerFeedback(
                new Feedback(null, "Ahmed", "Good experience")
        );

        // Act
        int size = feedbackService.getAllFeedback().size();

        // Assert
        assertEquals(2, size);
    }

    @Test
    void getSpecificFeedback_existingId_returnsFeedback() {

        // Arrange
        Feedback feedback = feedbackService.registerFeedback(
                new Feedback(null, "Sara", "Great service")
        );

        // Act
        Feedback fetchedFeedback =
                feedbackService.getSpecificFeedback(feedback.getId());

        // Assert
        assertNotNull(fetchedFeedback);
        assertSame(feedback, fetchedFeedback);
    }

    @Test
    void getSpecificFeedback_unknownId_returnsNull() {

        // Act
        Feedback fetchedFeedback =
                feedbackService.getSpecificFeedback("fd-99");

        // Assert
        assertNull(fetchedFeedback);
    }

    // ---------- UPDATE ----------

    @Test
    void updateExistingFeedback_existingId_updatesMessage() {

        // Arrange
        Feedback feedback = feedbackService.registerFeedback(
                new Feedback(null, "Sara", "Old message")
        );

        String originalId = feedback.getId();

        Feedback incomingFeedbackObj =
                new Feedback(null, "Sara", "New message");

        // Act
        Feedback updatedFeedback = feedbackService.updateExistingFeedback(
                originalId, incomingFeedbackObj
        );

        // Assert
        assertNotNull(updatedFeedback);
        assertEquals("New message", updatedFeedback.getMessage());
        assertEquals("Sara", updatedFeedback.getName());
        assertEquals(originalId, updatedFeedback.getId());
        assertSame(feedback, updatedFeedback);
    }

    @Test
    void updateExistingFeedback_unknownId_returnsNull() {

        // Arrange
        Feedback incomingFeedbackObj =
                new Feedback(null, "Sara", "New message");

        // Act
        Feedback updatedFeedback = feedbackService.updateExistingFeedback(
                "fd-99", incomingFeedbackObj
        );

        // Assert
        assertNull(updatedFeedback);
    }

    // ---------- DELETE ----------

    @Test
    void deleteSpecific_existingId_removesFeedback() {

        // Arrange
        Feedback feedback = feedbackService.registerFeedback(
                new Feedback(null, "Sara", "Great service")
        );

        // Act
        boolean deleted = feedbackService.deleteSpecific(feedback.getId());

        // Assert
        assertTrue(deleted);
        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void deleteSpecific_unknownId_returnsFalse() {

        // Act
        boolean deleted = feedbackService.deleteSpecific("fd-99");

        // Assert
        assertFalse(deleted);
    }

    @Test
    void deleteAll_populatedList_clearsList() {

        // Arrange
        feedbackService.registerFeedback(
                new Feedback(null, "Sara", "Great service")
        );

        feedbackService.registerFeedback(
                new Feedback(null, "Ahmed", "Good experience")
        );

        // Act
        boolean deleted = feedbackService.deleteAll();

        // Assert
        assertTrue(deleted);
        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }
}