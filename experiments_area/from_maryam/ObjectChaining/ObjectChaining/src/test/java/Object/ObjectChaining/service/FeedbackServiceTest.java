package Object.ObjectChaining.service;

import Object.ObjectChaining.model.Customer;
import Object.ObjectChaining.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

public class FeedbackServiceTest {

    private FeedbackService feedbackService;
    private CustomerService customerService;

    @BeforeEach
    void setUp() throws Exception {

        customerService = new CustomerService();
        feedbackService = new FeedbackService();

        Field field = FeedbackService.class.getDeclaredField("customerService");
        field.setAccessible(true);
        field.set(feedbackService, customerService);
    }

    @Test
    void addFeedback_existingCustomer_addsFeedback() {

        Customer customer = new Customer();
        customerService.addCustomer(customer);

        Feedback feedback = new Feedback();
        feedback.setCustomerId("1");

        Feedback result = feedbackService.addFeedback(feedback);

        assertNotNull(result);
        assertEquals("1", result.getId());
        assertEquals(1, feedbackService.feedbacks.size());
    }

    @Test
    void addFeedback_unknownCustomer_returnsNull() {

        Feedback feedback = new Feedback();
        feedback.setCustomerId("999");

        Feedback result = feedbackService.addFeedback(feedback);

        assertNull(result);
        assertTrue(feedbackService.feedbacks.isEmpty());
    }

    @Test
    void getAllFeedback_emptyList_returnsEmptyList() {

        assertNotNull(feedbackService.getAllFeedback());
        assertTrue(feedbackService.getAllFeedback().isEmpty());
    }

    @Test
    void getFeedback_existingId_returnsFeedback() {

        Customer customer = new Customer();
        customerService.addCustomer(customer);

        Feedback feedback = new Feedback();
        feedback.setCustomerId("1");

        feedbackService.addFeedback(feedback);

        Feedback result = feedbackService.getFeedback("1");

        assertSame(feedback, result);
    }

    @Test
    void getFeedback_unknownId_returnsNull() {

        Feedback result = feedbackService.getFeedback("999");

        assertNull(result);
    }
}