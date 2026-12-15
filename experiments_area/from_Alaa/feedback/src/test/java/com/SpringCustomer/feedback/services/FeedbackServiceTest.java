package com.SpringCustomer.feedback.services;

import com.SpringCustomer.feedback.models.Customer;
import com.SpringCustomer.feedback.models.Feedback;
import com.SpringCustomer.feedback.enums.FeedbackType;
import com.SpringCustomer.feedback.repository.FeedbackRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private FeedbackService feedbackService;

    // Helper method to create feedback
    private Feedback createFeedback(String name, String message) {

        Customer customer = new Customer();
        customer.setName(name);

        return new Feedback(
                message, FeedbackType.PRAISE, customer);
    }

    // ---------- CREATE ----------

    @Test
    void registerFeedback_validFeedback_savesFeedback() {

        // Arrange
        Feedback feedback =
                createFeedback("Sara", "Great service");

        when(feedbackRepository.save(feedback))
                .thenReturn(feedback);

        // Act
        Feedback registeredFeedback =
                feedbackService.registerFeedback(feedback);

        // Assert
        assertNotNull(registeredFeedback);
        assertEquals("Sara",
                registeredFeedback.getCustomer().getName());

        assertEquals("Great service",
                registeredFeedback.getMessage());

        assertSame(feedback, registeredFeedback);

        verify(feedbackRepository).save(feedback);
    }

    @Test
    void registerFeedback_multipleFeedbacks_savesBoth() {

        // Arrange
        Feedback firstFeedback =
                createFeedback("Sara", "Great service");

        Feedback secondFeedback =
                createFeedback("Ahmed", "Good experience");

        // Act
        feedbackService.registerFeedback(firstFeedback);
        feedbackService.registerFeedback(secondFeedback);

        // Assert
        verify(feedbackRepository).save(firstFeedback);
        verify(feedbackRepository).save(secondFeedback);
    }

    // ---------- READ ----------

    @Test
    void getAllFeedback_twoFeedbacks_returnsBoth() {

        // Arrange
        Feedback firstFeedback =
                createFeedback("Sara", "Great service");

        Feedback secondFeedback =
                createFeedback("Ahmed", "Good experience");

        when(feedbackRepository.findAll())
                .thenReturn(List.of(firstFeedback, secondFeedback));

        // Act
        List<Feedback> feedbacks =
                feedbackService.getAllFeedback();

        // Assert
        assertEquals(2, feedbacks.size());
        assertTrue(feedbacks.contains(firstFeedback));
        assertTrue(feedbacks.contains(secondFeedback));
    }

    @Test
    void getSpecificFeedback_existingId_returnsFeedback() {

        // Arrange
        String id = "feedback-uuid";

        Feedback feedback =
                createFeedback("Sara", "Great service");

        when(feedbackRepository.findById(id))
                .thenReturn(Optional.of(feedback));

        // Act
        Feedback fetchedFeedback =
                feedbackService.getSpecificFeedback(id);

        // Assert
        assertNotNull(fetchedFeedback);
        assertSame(feedback, fetchedFeedback);
    }

    @Test
    void getSpecificFeedback_unknownId_returnsNull() {

        // Arrange
        String id = "unknown-id";

        when(feedbackRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act
        Feedback fetchedFeedback =
                feedbackService.getSpecificFeedback(id);

        // Assert
        assertNull(fetchedFeedback);
    }

    // ---------- UPDATE ----------

    @Test
    void updateExistingFeedback_existingId_updatesMessage() {

        // Arrange
        String id = "feedback-uuid";

        Feedback feedback =
                createFeedback("Sara", "Old message");

        Feedback incomingFeedbackObj =
                createFeedback("Sara", "New message");

        Customer originalCustomer = feedback.getCustomer();

        when(feedbackRepository.findById(id))
                .thenReturn(Optional.of(feedback));

        when(feedbackRepository.save(feedback))
                .thenReturn(feedback);

        // Act
        Feedback updatedFeedback =
                feedbackService.updateExistingFeedback(
                        id, incomingFeedbackObj);

        // Assert
        assertNotNull(updatedFeedback);
        assertEquals("New message", updatedFeedback.getMessage());
        assertSame(originalCustomer, updatedFeedback.getCustomer());
        assertSame(feedback, updatedFeedback);

        verify(feedbackRepository).save(feedback);
    }

    @Test
    void updateExistingFeedback_unknownId_throwsException() {

        // Arrange
        String id = "unknown-id";

        Feedback incomingFeedbackObj =
                createFeedback("Sara", "New message");

        when(feedbackRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(NullPointerException.class,
                () -> feedbackService.updateExistingFeedback(
                        id, incomingFeedbackObj));

        verify(feedbackRepository, never()).save(any());
    }

    // ---------- DELETE ----------

    @Test
    void deleteSpecific_existingId_removesFeedback() {

        // Arrange
        String id = "feedback-uuid";

        Feedback feedback =
                createFeedback("Sara", "Great service");

        when(feedbackRepository.findById(id))
                .thenReturn(Optional.of(feedback));

        // Act
        boolean deleted = feedbackService.deleteSpecific(id);

        // Assert
        assertTrue(deleted);

        verify(feedbackRepository).deleteById(id);
    }

    @Test
    void deleteSpecific_unknownId_returnsFalse() {

        // Arrange
        String id = "unknown-id";

        when(feedbackRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act
        boolean deleted = feedbackService.deleteSpecific(id);

        // Assert
        assertFalse(deleted);

        verify(feedbackRepository, never()).deleteById(id);
    }

    @Test
    void deleteAll_feedbacks_deletesAllFeedback() {

        // Act
        boolean deleted = feedbackService.deleteAll();

        // Assert
        assertTrue(deleted);

        verify(feedbackRepository).deleteAll();
    }
}