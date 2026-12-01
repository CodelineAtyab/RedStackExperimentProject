package com.redstack.EmployeesApi.service;

import com.redstack.EmployeesApi.enums.FeedbackType;
import com.redstack.EmployeesApi.model.Customer;
import com.redstack.EmployeesApi.model.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class FeedbackServiceTest {
    private CustomerService customerService;
    private FeedbackService service;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
        service = new FeedbackService(customerService);
        customerService.createCustomer(new Customer(null, "Amina"));
    }

    @Test
    void getAllFeedback_empty_returnsEmptyList() {
        assertTrue(service.getAllFeedback().isEmpty());
    }

    @Test
    void getFeedbackById_unknownId_returnsEmptyOptional() {
        assertTrue(service.getFeedbackById("missing").isEmpty());
    }

    @Test
    void createFeedback_knownCustomer_assignsId() {
        Feedback result = service.createFeedback(new Feedback(null, "Great", "C1", FeedbackType.PRAISE)).orElseThrow();

        assertEquals("F1", result.id);
    }

    @Test
    void updateFeedback_unknownId_returnsEmptyOptional() {
        assertTrue(service.updateFeedback("missing", new Feedback(null, "Text", "C1", FeedbackType.SUGGESTION)).isEmpty());
    }

    @Test
    void deleteFeedback_unknownId_returnsEmptyOptional() {
        assertTrue(service.deleteFeedback("missing").isEmpty());
    }

    @Test
    void getFeedbackForCustomer_noFeedback_returnsEmptyList() {
        assertTrue(service.getFeedbackForCustomer("C1").isEmpty());
    }

    @Test
    void deleteFeedbackForCustomer_noFeedback_doesNotThrow() {
        assertDoesNotThrow(() -> service.deleteFeedbackForCustomer("C1"));
    }
}
