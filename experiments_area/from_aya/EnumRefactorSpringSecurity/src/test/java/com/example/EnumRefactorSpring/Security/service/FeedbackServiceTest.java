
package com.example.EnumRefactorSpring.Security.service;

import com.example.EnumRefactorSpring.Security.enums.FeedbackType;
import com.example.EnumRefactorSpring.Security.model.Customer;
import com.example.EnumRefactorSpring.Security.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {

    private FeedbackService feedbackService;
    private CustomerService customerService;
    private Customer customer;
    private Feedback feedback;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
        feedbackService = new FeedbackService(customerService);

        customer = new Customer();
        customer.setName("Aya");
        customerService.addCustomer(customer);

        feedback = new Feedback();
        feedback.setMessage("Good service");
        feedback.setCustomerId(customer.getId());
        feedback.setType(FeedbackType.PRAISE);
    }

    @Test
    void addFeedback_validCustomer_returnsFeedback() {

        Feedback result = feedbackService.addFeedback(feedback);

        assertNotNull(result);
        assertEquals("f1", result.getId());
        assertEquals(FeedbackType.PRAISE, result.getType());
    }

    @Test
    void addFeedback_unknownCustomer_returnsNull() {

        feedback.setCustomerId("c99");

        Feedback result = feedbackService.addFeedback(feedback);

        assertNull(result);
        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void getAllFeedback_returnsFeedbackList() {

        feedbackService.addFeedback(feedback);

        assertEquals(1, feedbackService.getAllFeedback().size());
    }
}
