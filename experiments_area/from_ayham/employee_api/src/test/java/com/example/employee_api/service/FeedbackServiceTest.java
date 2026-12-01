package com.example.employee_api.Service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.employee_api.Exceptions.FeedbackNotFoundException;
import com.example.employee_api.Exceptions.InvalidFeedbackCustomerException;
import com.example.employee_api.Model.Customer;
import com.example.employee_api.Model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FeedbackServiceTest {
    private CustomerService customerService;
    private FeedbackService feedbackService;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
        feedbackService = new FeedbackService(customerService);
        customer = new Customer();
        customer.id = "customer-1";
        customer.name = "Ayham";
        customerService.create(customer);
    }

    // ---------- CREATE ----------

    @Test
    void create_existingCustomer_addsAndReturnsFeedback() {
        Feedback feedback = feedback("feedback-1", "Great service", customer.id);

        assertSame(feedback, feedbackService.create(feedback));
        assertEquals(1, feedbackService.getAll().size());
        assertSame(feedback, feedbackService.getAll().get(0));
    }

    @Test
    void create_unknownCustomer_throws() {
        Feedback feedback = feedback("feedback-1", "Great service", "unknown");

        assertThrows(InvalidFeedbackCustomerException.class,() -> feedbackService.create(feedback));
        assertTrue(feedbackService.getAll().isEmpty());
    }

    // ---------- READ ----------

    @Test
    void getAll_emptyService_returnsEmptyList() {
        assertTrue(feedbackService.getAll().isEmpty());
    }

    @Test
    void findById_existingId_returnsSameFeedback() {
        Feedback feedback = feedback("feedback-1", "Great service", customer.id);
        feedbackService.create(feedback);

        assertSame(feedback, feedbackService.findById("feedback-1"));
    }

    @Test
    void findById_unknownId_throws() {
        assertThrows(FeedbackNotFoundException.class,() -> feedbackService.findById("unknown"));
    }

    @Test
    void findByCustomerId_returnsOnlyMatchingFeedbacks() {
        Feedback matching = feedback("feedback-1", "Great service", customer.id);
        customerService.create(customer("customer-2", "Ahmed"));
        feedbackService.create(matching);
        feedbackService.create(feedback("feedback-2", "Another customer", "customer-2"));

        assertEquals(1, feedbackService.findByCustomerId(customer.id).size());
        assertSame(matching, feedbackService.findByCustomerId(customer.id).get(0));
    }

    // ---------- UPDATE ----------

    @Test
    void update_existingId_replacesFeedbackAndKeepsId() {
        feedbackService.create(feedback("feedback-1", "Old message", customer.id));
        Feedback updated = feedback("different-id", "New message", customer.id);

        assertSame(updated, feedbackService.update("feedback-1", updated));
        assertEquals("feedback-1", updated.id);
        assertEquals("New message", feedbackService.findById("feedback-1").message);
        assertEquals(1, feedbackService.getAll().size());
    }

    @Test
    void update_unknownId_throws() {
        Feedback updated = feedback("feedback-1", "New message", customer.id);

        assertThrows(FeedbackNotFoundException.class,() -> feedbackService.update("unknown", updated));
    }

    @Test
    void update_unknownCustomer_throwsWithoutReplacingFeedback() {
        Feedback original = feedback("feedback-1", "Old message", customer.id);
        feedbackService.create(original);
        Feedback updated = feedback("feedback-1", "New message", "unknown");

        assertThrows(InvalidFeedbackCustomerException.class, () -> feedbackService.update("feedback-1", updated));
        assertSame(original, feedbackService.findById("feedback-1"));
    }

    // ---------- DELETE ----------

    @Test
    void delete_existingId_removesFeedback() {
        feedbackService.create(feedback("feedback-1", "Great service", customer.id));

        feedbackService.delete("feedback-1");

        assertTrue(feedbackService.getAll().isEmpty());
    }

    @Test
    void delete_unknownId_throws() {
        assertThrows(FeedbackNotFoundException.class,() -> feedbackService.delete("unknown"));
    }

    @Test
    void deleteByCustomerId_removesOnlyMatchingFeedbacks() {
        customerService.create(customer("customer-2", "Ahmed"));
        feedbackService.create(feedback("feedback-1", "Customer one", customer.id));
        Feedback otherCustomerFeedback = feedback("feedback-2", "Customer two", "customer-2");
        feedbackService.create(otherCustomerFeedback);

        feedbackService.deleteByCustomerId(customer.id);

        assertEquals(1, feedbackService.getAll().size());
        assertSame(otherCustomerFeedback, feedbackService.getAll().get(0));
    }

    private static Feedback feedback(String id, String message, String customerId) {
        Feedback feedback = new Feedback();
        feedback.id = id;
        feedback.message = message;
        feedback.customerId = customerId;
        return feedback;
    }

    private static Customer customer(String id, String name) {
        Customer customer = new Customer();
        customer.id = id;
        customer.name = name;
        return customer;
    }
}
