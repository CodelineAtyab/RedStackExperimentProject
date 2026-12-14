package com.redstack.EmployeesApi.service;

import com.redstack.EmployeesApi.enums.FeedbackType;
import com.redstack.EmployeesApi.model.Customer;
import com.redstack.EmployeesApi.model.Feedback;
import com.redstack.EmployeesApi.repository.CustomerRepository;
import com.redstack.EmployeesApi.repository.FeedbackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class FeedbackServiceTest {
    private FeedbackRepository feedbackRepository;
    private CustomerRepository customerRepository;
    private FeedbackService service;
    private Customer customer;

    @BeforeEach
    void setUp() {
        feedbackRepository = mock(FeedbackRepository.class);
        customerRepository = mock(CustomerRepository.class);
        service = new FeedbackService(feedbackRepository, customerRepository);
        customer = mock(Customer.class);
    }

    @Test
    void getAllFeedback_empty_returnsEmptyList() {
        when(feedbackRepository.findAll()).thenReturn(List.of());

        assertTrue(service.getAllFeedback().isEmpty());
    }

    @Test
    void getFeedbackById_unknownId_returnsEmptyOptional() {
        when(feedbackRepository.findById("missing"))
                .thenReturn(Optional.empty());

        assertTrue(service.getFeedbackById("missing").isEmpty());
    }

    @Test
    void createFeedback_knownCustomer_savesFeedbackWithCustomer() {
        when(customerRepository.findById("C1"))
                .thenReturn(Optional.of(customer));
        when(feedbackRepository.save(any(Feedback.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Feedback feedback = new Feedback("Great", null, FeedbackType.PRAISE);

        Feedback result = service.createFeedback("C1", feedback).orElseThrow();

        assertSame(customer, result.getCustomer());
        verify(feedbackRepository).save(feedback);
    }

    @Test
    void updateFeedback_unknownId_returnsEmptyOptional() {
        when(customerRepository.findById("C1"))
                .thenReturn(Optional.of(customer));
        when(feedbackRepository.findById("missing"))
                .thenReturn(Optional.empty());

        Feedback changes =
                new Feedback("Text", null, FeedbackType.SUGGESTION);

        assertTrue(
                service.updateFeedback("missing", changes, "C1").isEmpty()
        );
    }

    @Test
    void deleteFeedback_unknownId_returnsEmptyOptional() {
        when(feedbackRepository.findById("missing"))
                .thenReturn(Optional.empty());

        assertTrue(service.deleteFeedback("missing").isEmpty());
        verify(feedbackRepository, never()).delete(any(Feedback.class));
    }

    @Test
    void getFeedbackForCustomer_noFeedback_returnsEmptyList() {
        when(feedbackRepository.findByCustomer_Id("C1"))
                .thenReturn(List.of());

        assertTrue(service.getFeedbackForCustomer("C1").isEmpty());
    }

    @Test
    void deleteFeedbackForCustomer_noFeedback_doesNotThrow() {
        assertDoesNotThrow(() -> service.deleteFeedbackForCustomer("C1"));
        verify(feedbackRepository).deleteByCustomer_Id("C1");
    }
}