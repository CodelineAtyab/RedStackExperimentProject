package com.Employees.EmpAPI.Service;

import com.Employees.EmpAPI.Controller.CustomerController;
import com.Employees.EmpAPI.Controller.FeedbackController.Feedback;
import com.Employees.EmpAPI.Models.Customer;
import com.Employees.EmpAPI.enums.FeedbackType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FeedbackServiceTest {
    private FeedbackService service;

    @BeforeEach
    void setUp() {
        service = new FeedbackService();
        service.getAllFeedback().clear();
        CustomerController.listOfCustomers.clear();
        CustomerController.listOfCustomers.add(new Customer("C1", "Ali"));
    }

    @AfterEach
    void cleanUp() {
        service.getAllFeedback().clear();
        CustomerController.listOfCustomers.clear();
    }

    // ---------- CREATE ----------
    @Test
    void newFeedbackk_existingCustomer_addsToList() {
        Feedback feedback = new Feedback("1", "Good", "C1", FeedbackType.PRAISE);
        Feedback saved = service.newFeedbackk(feedback);
        assertSame(feedback, saved);
        assertEquals(List.of(feedback), service.getAllFeedback());
    }

    @Test
    void newFeedbackk_unknownCustomer_rejectsFeedback() {
        Feedback feedback = new Feedback("1", "Good", "C99", FeedbackType.PRAISE);
        assertNull(service.newFeedbackk(feedback));
        assertTrue(service.getAllFeedback().isEmpty());
    }

    @Test
    void newFeedbackk_missingCustomer_rejectsFeedback() {
        Feedback feedback = new Feedback("1", "Good", null, FeedbackType.PRAISE);
        assertNull(service.newFeedbackk(feedback));
        assertTrue(service.getAllFeedback().isEmpty());
    }

    @Test
    void newFeedbackk_emptyCustomer_rejectsFeedback() {
        Feedback feedback = new Feedback("1", "Good", "", FeedbackType.PRAISE);
        assertNull(service.newFeedbackk(feedback));
        assertTrue(service.getAllFeedback().isEmpty());
    }

    // ---------- READ ----------
    @Test
    void getAllFeedback_emptyList_returnsEmptyList() {
        assertTrue(service.getAllFeedback().isEmpty());
    }

    @Test
    void getAllFeedback_twoFeedbacks_returnsBoth() {
        Feedback first = new Feedback("1", "Good", "C1", FeedbackType.PRAISE);
        Feedback second = new Feedback("2", "Great", "C1", FeedbackType.PRAISE);
        service.newFeedbackk(first);
        service.newFeedbackk(second);
        assertEquals(List.of(first, second), service.getAllFeedback());
    }

    @Test
    void getSpecificId_existingId_returnsFeedback() {
        Feedback feedback = new Feedback("1", "Good", "C1", FeedbackType.PRAISE);
        service.newFeedbackk(feedback);
        assertSame(feedback, service.getSpecificId("1"));
    }

    @Test
    void getSpecificId_unknownId_returnsNull() {
        service.newFeedbackk(new Feedback("1", "Good", "C1", FeedbackType.PRAISE));
        assertNull(service.getSpecificId("99"));
    }

    // ---------- UPDATE ----------
    @Test
    void updatee_existingId_updatesMessageAndKeepsIdAndCustomer() {
        service.newFeedbackk(new Feedback("1", "Old", "C1", FeedbackType.PRAISE));
        Feedback updated = service.updatee("1", new Feedback("2", "New", "C2", FeedbackType.SUGGESTION));
        assertNotNull(updated);
        assertEquals("1", updated.id());
        assertEquals("New", updated.message());
        assertEquals("C1", updated.customerId());
        assertEquals(FeedbackType.SUGGESTION, updated.type());
        assertSame(updated, service.getSpecificId("1"));
    }

    @Test
    void updatee_unknownId_returnsNull() {
        assertNull(service.updatee("99", new Feedback("99", "New", "C1", FeedbackType.PRAISE)));
    }

    // ---------- DELETE ----------
    @Test
    void deletee_existingId_removesFeedback() {
        service.newFeedbackk(new Feedback("1", "Good", "C1", FeedbackType.PRAISE));
        assertTrue(service.deletee("1"));
        assertTrue(service.getAllFeedback().isEmpty());
    }

    @Test
    void deletee_unknownId_returnsFalse() {
        assertFalse(service.deletee("99"));
    }

    @Test
    void deleteAlll_confirmed_clearsList() {
        service.newFeedbackk(new Feedback("1", "Good", "C1", FeedbackType.PRAISE));
        assertTrue(service.deleteAlll(true));
        assertTrue(service.getAllFeedback().isEmpty());
    }

    @Test
    void deleteAlll_falseConfirmation_keepsList() {
        Feedback feedback = new Feedback("1", "Good", "C1", FeedbackType.PRAISE);
        service.newFeedbackk(feedback);
        assertFalse(service.deleteAlll(false));
        assertEquals(List.of(feedback), service.getAllFeedback());
    }

    @Test
    void deleteAlll_missingConfirmation_keepsList() {
        Feedback feedback = new Feedback("1", "Good", "C1", FeedbackType.PRAISE);
        service.newFeedbackk(feedback);
        assertFalse(service.deleteAlll(null));
        assertEquals(List.of(feedback), service.getAllFeedback());
    }
}
