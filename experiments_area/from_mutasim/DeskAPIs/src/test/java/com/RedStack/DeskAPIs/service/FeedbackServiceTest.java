package com.RedStack.DeskAPIs.service;

import com.RedStack.DeskAPIs.model.Customer;
import com.RedStack.DeskAPIs.model.Feedback;
import com.RedStack.DeskAPIs.enums.FeedbackType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {
    private CustomerService customerService;
    private FeedbackService feedbackService;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
        feedbackService = new FeedbackService(customerService);
        customer = customerService.registerCustomer("Sara");
    }

    // --- CREATE ---

    @Test
    void registerFeedback_existingCustomer_createsFeedback() {
        Feedback feedback = feedbackService.registerFeedback(
                customer.id,
                "Excellent service",
                FeedbackType.PRAISE
        );
        assertNotNull(feedback);
        assertEquals(customer.id, feedback.customerId);
        assertEquals("Excellent service", feedback.comment);
        assertEquals(FeedbackType.PRAISE, feedback.type);
        assertEquals(1, feedbackService.getAllFeedbacks().size());
    }

    @Test
    void registerFeedback_validInput_generatesId() {
        Feedback feedback = feedbackService.registerFeedback(
                customer.id,
                "Excellent service",
                FeedbackType.PRAISE
        );
        assertNotNull(feedback.id);
        assertEquals("f1", feedback.id);
    }

    @Test
    void registerFeedback_unknownCustomer_returnsNull() {
        Feedback feedback = feedbackService.registerFeedback(
                "c999",
                "Excellent service",
                FeedbackType.PRAISE
        );
        assertNull(feedback);
        assertTrue(feedbackService.getAllFeedbacks().isEmpty());
    }

    // --- READ ---
    @Test
    void getAllFeedbacks_emptyList_returnsEmptyList() {
        assertTrue(feedbackService.getAllFeedbacks().isEmpty());
    }

    @Test
    void getAllFeedbacks_existingFeedback_returnsAllFeedback() {
        feedbackService.registerFeedback(customer.id, "Excellent", FeedbackType.PRAISE);
        feedbackService.registerFeedback(customer.id, "Very good", FeedbackType.PRAISE);
        assertEquals(2, feedbackService.getAllFeedbacks().size());
    }

    @Test
    void getSpecificFeedback_existingId_returnsFeedback() {
        Feedback feedback = feedbackService.registerFeedback(
                customer.id,
                "Excellent service",
                FeedbackType.PRAISE
        );
        Feedback found = feedbackService.getSpecificFeedback(feedback.id);
        assertSame(feedback, found);
    }

    @Test
    void getSpecificFeedback_unknownId_returnsNull() {
        Feedback feedback = feedbackService.getSpecificFeedback("f999");
        assertNull(feedback);
    }
}