package org.example;

import org.example.repository.CustomerRepository;
import org.example.repository.FeedbackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private CustomerRepository customerRepository;

    private FeedbackService service;

    @BeforeEach
    void setUp() {
        service = new FeedbackService(feedbackRepository, customerRepository);
    }

    @Test
    void createFeedback_addsAndReturnsFeedback() {
        Customer customer = new Customer("C1", "Omar");
        when(customerRepository.findById("C1")).thenReturn(Optional.of(customer));
        when(feedbackRepository.save(any(Feedback.class))).thenAnswer(invocation -> {
            Feedback f = invocation.getArgument(0);
            if (f.getId() == null) {
                f.setId("uuid-f1");
            }
            return f;
        });

        Feedback created = service.createFeedback(null, "Great service", "C1", FeedbackType.PRAISE);

        assertNotNull(created);
        assertEquals("uuid-f1", created.getId());
        assertEquals("Great service", created.getMessage());
        assertEquals("C1", created.getCustomerId());
        assertEquals(FeedbackType.PRAISE, created.getType());
        verify(feedbackRepository).save(any(Feedback.class));
    }

    @Test
    void getAllFeedbacks_returnsAllFeedbacks() {
        Feedback f1 = new Feedback("uuid-f1", "Great service", "C1", FeedbackType.PRAISE);
        Feedback f2 = new Feedback("uuid-f2", "Fast response", "C2", FeedbackType.SUGGESTION);
        when(feedbackRepository.findAll()).thenReturn(List.of(f1, f2));

        List<Feedback> all = service.getAllFeedbacks();

        assertEquals(2, all.size());
        assertTrue(all.contains(f1));
        assertTrue(all.contains(f2));
    }

    @Test
    void getFeedbackById_existingId_returnsFeedback() {
        Feedback f1 = new Feedback("uuid-f1", "Great service", "C1", FeedbackType.PRAISE);
        when(feedbackRepository.findById("uuid-f1")).thenReturn(Optional.of(f1));

        Feedback found = service.getFeedbackById("uuid-f1");

        assertEquals("uuid-f1", found.getId());
        assertEquals("Great service", found.getMessage());
    }

    @Test
    void getFeedbackById_missingId_throwsException() {
        when(feedbackRepository.findById("MISSING")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.getFeedbackById("MISSING"));
    }

    @Test
    void updateFeedback_existingId_updatesMessageAndType() {
        Feedback existing = new Feedback("uuid-f1", "Old message", "C1", FeedbackType.COMPLAIN);
        when(feedbackRepository.findById("uuid-f1")).thenReturn(Optional.of(existing));
        when(feedbackRepository.save(any(Feedback.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Feedback updated = service.updateFeedback("uuid-f1", "New message", FeedbackType.SUGGESTION);

        assertEquals("New message", updated.getMessage());
        assertEquals(FeedbackType.SUGGESTION, updated.getType());
        verify(feedbackRepository).save(existing);
    }

    @Test
    void updateFeedback_missingId_throwsException() {
        when(feedbackRepository.findById("MISSING")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.updateFeedback("MISSING", "New message", FeedbackType.PRAISE));
    }

    @Test
    void deleteFeedback_existingId_deletesFeedback() {
        when(feedbackRepository.existsById("uuid-f1")).thenReturn(true);

        service.deleteFeedback("uuid-f1");

        verify(feedbackRepository).deleteById("uuid-f1");
    }

    @Test
    void deleteFeedback_missingId_throwsException() {
        when(feedbackRepository.existsById("MISSING")).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> service.deleteFeedback("MISSING"));
        verify(feedbackRepository, never()).deleteById(anyString());
    }
}