package com.example.HTTPAuth.service;

import com.example.HTTPAuth.enums.FeedbackType;
import com.example.HTTPAuth.model.Customer;
import com.example.HTTPAuth.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private FeedbackService feedbackService;

    private Customer customer;
    private Feedback feedback;

    @BeforeEach
    void setUp() {

        customer = new Customer();
        customer.setId("c1");
        customer.setName("Aya");

        feedback = new Feedback();
        feedback.setMessage("Good service");
        feedback.setCustomerId("c1");
        feedback.setType(FeedbackType.PRAISE);
    }

    @Test
    void addFeedback_validCustomer_returnsFeedback() {

        when(customerService.getCustomerById("c1"))
                .thenReturn(customer);

        Feedback result = feedbackService.addFeedback(feedback);

        assertNotNull(result);
        assertEquals("f1", result.getId());
        assertEquals(FeedbackType.PRAISE, result.getType());
    }

    @Test
    void addFeedback_unknownCustomer_returnsNull() {

        when(customerService.getCustomerById("c99"))
                .thenReturn(null);

        feedback.setCustomerId("c99");

        Feedback result = feedbackService.addFeedback(feedback);

        assertNull(result);
        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void getAllFeedback_returnsFeedbackList() {

        when(customerService.getCustomerById("c1"))
                .thenReturn(customer);

        feedbackService.addFeedback(feedback);

        assertEquals(1, feedbackService.getAllFeedback().size());
    }
}
