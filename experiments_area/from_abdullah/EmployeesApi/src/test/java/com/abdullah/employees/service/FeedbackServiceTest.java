package com.abdullah.employees.service;

import com.abdullah.employees.Customer;
import com.abdullah.employees.Feedback;
import com.abdullah.employees.FeedbackType;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false"})
@Import({FeedbackService.class, CustomerService.class})
class FeedbackServiceTest {

    @Autowired
    private FeedbackService feedback;

    @Autowired
    private CustomerService customers;

    @Test
    void addFeedback_generatesUuidAndLinksCustomer() {
        String customer = customerId("Sara");
        Feedback saved = feedback.addFeedback(newFeedback("Great", FeedbackType.PRAISE), customer);
        assertEquals(saved.id, UUID.fromString(saved.id).toString());
        assertEquals(customer, saved.getCustomerId());
    }

    @Test
    void addFeedback_unknownCustomer_throwsBadRequest() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class, () ->
                feedback.addFeedback(newFeedback("Great", FeedbackType.PRAISE), "missing"));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void getAllFeedback_returnsBoth() {
        String customer = customerId("Sara");
        feedback.addFeedback(newFeedback("First", FeedbackType.PRAISE), customer);
        feedback.addFeedback(newFeedback("Second", FeedbackType.SUGGESTION), customer);
        assertEquals(2, feedback.getAllFeedback().size());
    }

    @Test
    void getFeedback_knownId_returnsStoredFeedback() {
        Feedback saved = feedback.addFeedback(newFeedback("Great", FeedbackType.PRAISE), customerId("Sara"));
        assertEquals("Great", feedback.getFeedback(saved.id).message);
    }

    @Test
    void getFeedback_unknownId_throwsNotFound() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> feedback.getFeedback("missing"));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void updateFeedback_updatesTypeNameAndCustomer() {
        Feedback original = feedback.addFeedback(newFeedback("Old", FeedbackType.COMPLAIN), customerId("Sara"));
        String newCustomer = customerId("Salma");
        Feedback updated = feedback.updateFeedback(original.id, newFeedback("New", FeedbackType.PRAISE), newCustomer);
        assertEquals(original.id, updated.id);
        assertEquals(FeedbackType.PRAISE, feedback.getFeedback(updated.id).type);
        assertEquals("New", updated.message);
        assertEquals(newCustomer, updated.getCustomerId());
    }

    @Test
    void deleteFeedback_removesFeedback() {
        Feedback saved = feedback.addFeedback(newFeedback("Great", FeedbackType.PRAISE), customerId("Sara"));
        feedback.deleteFeedback(saved.id);
        assertTrue(feedback.findFeedback(saved.id).isEmpty());
    }

    @Test
    void getCustomerFeedback_filtersByCustomer() {
        String first = customerId("Sara");
        Feedback expected = feedback.addFeedback(newFeedback("First", FeedbackType.PRAISE), first);
        feedback.addFeedback(newFeedback("Second", FeedbackType.PRAISE), customerId("Ali"));
        var result = feedback.getCustomerFeedback(first);
        assertEquals(1, result.size());
        assertEquals(expected.id, result.get(0).id);
    }

    @Test
    void getCustomerFeedback_unknownCustomer_throwsNotFound() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> feedback.getCustomerFeedback("missing"));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void deleteCustomer_noFeedback_removesCustomer() {
        String customer = customerId("Sara");
        feedback.deleteCustomer(customer);
        assertFalse(customers.customerExists(customer));
    }

    @Test
    void deleteCustomer_linkedFeedback_returnsConflict() {
        String customer = customerId("Sara");
        feedback.addFeedback(newFeedback("Great", FeedbackType.PRAISE), customer);
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> feedback.deleteCustomer(customer));
        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertTrue(customers.customerExists(customer));
    }

    private String customerId(String name) {
        return customers.addCustomer(new Customer(null, name)).id;
    }

    private Feedback newFeedback(String message, FeedbackType type) {
        Feedback item = new Feedback();
        item.message = message;
        item.type = type;
        return item;
    }
}
