package com.abdullah.employees.service;

import com.abdullah.employees.Customer;
import com.abdullah.employees.Feedback;
import com.abdullah.employees.FeedbackType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {

    private CustomerService customerService;
    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
        feedbackService = new FeedbackService(customerService);
    }

    @Test
    void addFeedback_knownCustomer_returnsSameFeedback() {
        addCustomer("c1");
        Feedback feedback = feedback("f1", "Great service", "c1");

        Feedback created = feedbackService.addFeedback(feedback);

        assertSame(feedback, created);
    }

    @Test
    void addFeedback_unknownCustomer_throwsBadRequest() {
        Feedback feedback = feedback("f1", "Great service", "missing");

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> feedbackService.addFeedback(feedback));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
    }

    @Test
    void getAllFeedback_twoFeedbackItems_returnsBoth() {
        addCustomer("c1");
        Feedback first = feedbackService.addFeedback(feedback("f1", "First", "c1"));
        Feedback second = feedbackService.addFeedback(feedback("f2", "Second", "c1"));

        assertEquals(List.of(first, second), feedbackService.getAllFeedback());
    }

    @Test
    void getFeedback_knownId_returnsMatchingFeedback() {
        addCustomer("c1");
        Feedback feedback = feedbackService.addFeedback(feedback("f1", "Great service", "c1"));

        assertSame(feedback, feedbackService.getFeedback("f1"));
    }

    @Test
    void getFeedback_unknownId_throwsNotFound() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> feedbackService.getFeedback("missing"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void updateFeedback_knownFeedbackAndCustomer_updatesFieldsAndKeepsId() {
        addCustomer("c1");
        addCustomer("c2");
        Feedback original = feedback("f1", "Old", "c1");
        original.type = FeedbackType.COMPLAIN;
        feedbackService.addFeedback(original);

        Feedback replacement = feedback("f2", "New", "c2");
        replacement.type = FeedbackType.PRAISE;
        Feedback updated = feedbackService.updateFeedback("f1", replacement);

        assertEquals(FeedbackType.PRAISE, updated.type);
        assertEquals("New", updated.message);
        assertEquals("c2", updated.customerId);
        assertEquals("f1", updated.id);
    }

    @Test
    void deleteFeedback_knownId_removesFeedback() {
        addCustomer("c1");
        feedbackService.addFeedback(feedback("f1", "Great service", "c1"));

        feedbackService.deleteFeedback("f1");

        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void getCustomerFeedback_twoCustomers_returnsOnlyMatchingFeedback() {
        addCustomer("c1");
        addCustomer("c2");
        Feedback first = feedbackService.addFeedback(feedback("f1", "First", "c1"));
        feedbackService.addFeedback(feedback("f2", "Second", "c2"));

        assertEquals(List.of(first), feedbackService.getCustomerFeedback("c1"));
    }

    @Test
    void getCustomerFeedback_unknownCustomer_throwsNotFound() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> feedbackService.getCustomerFeedback("missing"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void deleteCustomer_noFeedback_removesCustomer() {
        addCustomer("c1");

        feedbackService.deleteCustomer("c1");

        assertFalse(customerService.customerExists("c1"));
    }

    @Test
    void deleteCustomer_hasFeedback_throwsConflictAndKeepsCustomer() {
        addCustomer("c1");
        feedbackService.addFeedback(feedback("f1", "Great service", "c1"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> feedbackService.deleteCustomer("c1"));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertTrue(customerService.customerExists("c1"));
    }

    private void addCustomer(String id) {
        Customer customer = new Customer();
        customer.id = id;
        customer.name = "Customer " + id;
        customerService.addCustomer(customer);
    }

    private Feedback feedback(String id, String message, String customerId) {
        Feedback feedback = new Feedback();
        feedback.id = id;
        feedback.message = message;
        feedback.customerId = customerId;
        return feedback;
    }
}
