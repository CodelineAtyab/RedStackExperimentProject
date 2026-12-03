package com.example.ObjectChaining.services;

import com.example.ObjectChaining.model.Customer;
import com.example.ObjectChaining.model.Feedback;
import com.example.ObjectChaining.service.CustomerService;
import com.example.ObjectChaining.service.FeedbackService;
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
        feedback.setCustomerId(customer.getId());
        feedback.setMessage("Good service");
    }

    @Test
    void addFeedback_validCustomer_returnsFeedbackWithId() {
        Feedback result = feedbackService.addFeedback(feedback);

        assertNotNull(result.getId());
        assertEquals("f1", result.getId());
        assertSame(feedback, result);
        assertEquals(1, feedbackService.getAllFeedback().size());
    }

    @Test
    void addFeedback_unknownCustomer_returnsNull() {
        feedback.setCustomerId("c99");

        Feedback result = feedbackService.addFeedback(feedback);

        assertNull(result);
        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void getAllFeedback_feedbackExists_returnsAllFeedback() {
        feedbackService.addFeedback(feedback);

        Feedback secondFeedback = new Feedback();
        secondFeedback.setCustomerId(customer.getId());
        secondFeedback.setMessage("Excellent service");
        feedbackService.addFeedback(secondFeedback);

        assertEquals(2, feedbackService.getAllFeedback().size());
    }

    @Test
    void getFeedbackById_existingId_returnsFeedback() {
        feedbackService.addFeedback(feedback);

        Feedback result = feedbackService.getFeedbackById("f1");

        assertSame(feedback, result);
        assertEquals("Good service", result.getMessage());
    }

    @Test
    void getFeedbackById_unknownId_returnsNull() {
        Feedback result = feedbackService.getFeedbackById("f99");

        assertNull(result);
    }

    @Test
    void getCustomerFeedback_existingCustomerId_returnsMatchingFeedback() {
        feedbackService.addFeedback(feedback);

        Feedback secondFeedback = new Feedback();
        secondFeedback.setCustomerId("c99");
        secondFeedback.setMessage("Other feedback");
        // This feedback cannot be added through addFeedback because c99 does not exist.

        assertEquals(1, feedbackService.getCustomerFeedback(customer.getId()).size());
        assertSame(feedback, feedbackService.getCustomerFeedback(customer.getId()).get(0));
    }

    @Test
    void updateFeedback_existingId_updatesFeedback() {
        feedbackService.addFeedback(feedback);

        Feedback updatedFeedback = new Feedback();
        updatedFeedback.setCustomerId(customer.getId());
        updatedFeedback.setMessage("Excellent service");

        Feedback result = feedbackService.updateFeedback("f1", updatedFeedback);

        assertSame(feedback, result);
        assertEquals("Excellent service", result.getMessage());
        assertEquals(customer.getId(), result.getCustomerId());
    }

    @Test
    void updateFeedback_unknownId_returnsNull() {
        Feedback updatedFeedback = new Feedback();
        updatedFeedback.setCustomerId(customer.getId());
        updatedFeedback.setMessage("Updated message");

        Feedback result = feedbackService.updateFeedback("f99", updatedFeedback);

        assertNull(result);
    }

    @Test
    void updateFeedback_unknownCustomer_returnsNull() {
        feedbackService.addFeedback(feedback);

        Feedback updatedFeedback = new Feedback();
        updatedFeedback.setCustomerId("c99");
        updatedFeedback.setMessage("Updated message");

        Feedback result = feedbackService.updateFeedback("f1", updatedFeedback);

        assertNull(result);
        assertEquals("Good service", feedback.getMessage());
    }

    @Test
    void deleteFeedback_existingId_removesFeedback() {
        feedbackService.addFeedback(feedback);

        boolean result = feedbackService.deleteFeedback("f1");

        assertTrue(result);
        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void deleteFeedback_unknownId_returnsFalse() {
        boolean result = feedbackService.deleteFeedback("f99");

        assertFalse(result);
    }

    @Test
    void deleteCustomerFeedback_existingCustomerId_removesCustomerFeedback() {
        feedbackService.addFeedback(feedback);

        feedbackService.deleteCustomerFeedback(customer.getId());

        assertTrue(feedbackService.getCustomerFeedback(customer.getId()).isEmpty());
        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }
}
