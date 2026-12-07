package com.example.empapi.service;

import com.example.empapi.enums.FeedbackType;
import com.example.empapi.model.Customer;
import com.example.empapi.model.Feedback;
import com.example.empapi.repository.FeedbackRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private FeedbackRepository feedbackRepository;

    @InjectMocks
    private FeedbackService feedbackService;

    @Test
    void createSavesTheFeedback() {
        Feedback feedback = new Feedback(new Customer("Sara"), "Great", 5, FeedbackType.PRAISE);
        when(feedbackRepository.save(feedback)).thenReturn(feedback);

        Feedback saved = feedbackService.create(feedback);

        assertEquals("Great", saved.getText());
        assertEquals(FeedbackType.PRAISE, saved.getType());
        verify(feedbackRepository).save(feedback);
    }

    @Test
    void findAllReturnsAllFeedback() {
        Feedback feedback = new Feedback(new Customer("Sara"), "Great", 5, FeedbackType.PRAISE);
        when(feedbackRepository.findAll()).thenReturn(List.of(feedback));

        assertEquals(1, feedbackService.findAll().size());
    }

    @Test
    void findByIdReturnsTheFeedback() {
        Feedback feedback = new Feedback(new Customer("Sara"), "Great", 5, FeedbackType.PRAISE);
        when(feedbackRepository.findById("id1")).thenReturn(Optional.of(feedback));

        assertSame(feedback, feedbackService.findById("id1"));
    }

    @Test
    void findByIdReturnsNullWhenMissing() {
        when(feedbackRepository.findById("missing")).thenReturn(Optional.empty());

        assertNull(feedbackService.findById("missing"));
    }

    @Test
    void findByTypeReturnsOnlyThatType() {
        Feedback complaint = new Feedback(new Customer("Sara"), "Slow", 2, FeedbackType.COMPLAIN);
        when(feedbackRepository.findByType(FeedbackType.COMPLAIN)).thenReturn(List.of(complaint));

        List<Feedback> result = feedbackService.findByType(FeedbackType.COMPLAIN);

        assertEquals(1, result.size());
        assertEquals(FeedbackType.COMPLAIN, result.get(0).getType());
    }

    @Test
    void findByCustomerNameReturnsTheirFeedback() {
        Feedback feedback = new Feedback(new Customer("Sara"), "Great", 5, FeedbackType.PRAISE);
        when(feedbackRepository.findByCustomerName("Sara")).thenReturn(List.of(feedback));

        assertEquals(1, feedbackService.findByCustomerName("Sara").size());
    }

    @Test
    void updateChangesTheFields() {
        Feedback feedback = new Feedback(new Customer("Sara"), "Great", 5, FeedbackType.PRAISE);
        when(feedbackRepository.findById("id1")).thenReturn(Optional.of(feedback));
        when(feedbackRepository.save(feedback)).thenReturn(feedback);

        Feedback updated = feedbackService.update("id1", "Slow", 2, FeedbackType.COMPLAIN);

        assertEquals("Slow", updated.getText());
        assertEquals(2, updated.getRating());
        assertEquals(FeedbackType.COMPLAIN, updated.getType());
        verify(feedbackRepository).save(feedback);
    }

    @Test
    void updateReturnsNullWhenMissing() {
        when(feedbackRepository.findById("missing")).thenReturn(Optional.empty());

        assertNull(feedbackService.update("missing", "Text", 1, FeedbackType.SUGGESTION));
    }

    @Test
    void deleteReturnsFalseWhenMissing() {
        when(feedbackRepository.existsById("missing")).thenReturn(false);

        assertFalse(feedbackService.delete("missing"));
        verify(feedbackRepository, never()).deleteById("missing");
    }

    @Test
    void deleteRemovesTheFeedback() {
        when(feedbackRepository.existsById("id1")).thenReturn(true);

        assertTrue(feedbackService.delete("id1"));
        verify(feedbackRepository).deleteById("id1");
    }
}