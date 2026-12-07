
package com.reddesk.desk_api.Service;

import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {

    private CustomerService customerService;
    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
        feedbackService = new FeedbackService(customerService);

        Customer customer = new Customer();
        customer.id = "1";
        customer.name = "Kumail";

        customerService.addCustomer(customer);
    }

    // CREATE

    @Test
    void addFeedback_validFeedback_addsFeedback() {
        Feedback feedback = new Feedback("1", "Good service", "1");

        Feedback result = feedbackService.addFeedback(feedback);

        assertSame(feedback, result);
        assertEquals(1, feedbackService.getAllFeedback().size());
    }

    @Test
    void addFeedback_unknownCustomer_throwsException() {
        Feedback feedback = new Feedback("2", "Bad service", "999");

        assertThrows(IllegalArgumentException.class, () -> {
            feedbackService.addFeedback(feedback);
        });

        assertEquals(0, feedbackService.getAllFeedback().size());
    }

    // READ ALL

    @Test
    void getAllFeedback_feedbackExists_returnsAllFeedback() {
        Feedback feedback1 = new Feedback("1", "Good service", "1");
        Feedback feedback2 = new Feedback("2", "Fast service", "1");

        feedbackService.addFeedback(feedback1);
        feedbackService.addFeedback(feedback2);

        assertEquals(2, feedbackService.getAllFeedback().size());
    }

    // READ ONE

    @Test
    void getFeedbackById_existingId_returnsFeedback() {
        Feedback feedback = new Feedback("1", "Good service", "1");

        feedbackService.addFeedback(feedback);

        assertNotNull(feedbackService.getFeedbackById("1").orElse(null));
        assertSame(feedback, feedbackService.getFeedbackById("1").get());
    }

    @Test
    void getFeedbackById_unknownId_returnsEmpty() {
        assertTrue(feedbackService.getFeedbackById("999").isEmpty());
    }
}
