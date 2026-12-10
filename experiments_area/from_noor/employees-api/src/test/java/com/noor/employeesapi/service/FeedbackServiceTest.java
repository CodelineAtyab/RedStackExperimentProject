package com.noor.employeesapi.service;

import com.noor.employeesapi.repository.FeedbackRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FeedbackServiceTest {

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private FeedbackService feedbackService;

    @Test
    void getAllFeedback_emptyList_returnsEmptyList() {
        when(feedbackRepository.findAll()).thenReturn(List.of());

        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void getFeedbackById_unknownId_returnsNull() {
        when(feedbackRepository.findById("99"))
                .thenReturn(Optional.empty());

        assertNull(feedbackService.getFeedbackById("99"));
    }

    @Test
    void deleteFeedback_unknownId_returnsFalse() {
        when(feedbackRepository.findById("99"))
                .thenReturn(Optional.empty());

        assertFalse(feedbackService.deleteFeedback("99"));

        verify(feedbackRepository, never()).deleteById("99");
    }
}