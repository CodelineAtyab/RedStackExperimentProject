package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {

    private CustomerService service;

    @BeforeEach
    void setUp() {
        service = new CustomerService();
    }

    @Test
    void createCustomer_addsAndReturnsCustomer() {
        Customer created = service.createCustomer("C1", "Omar");

        assertNotNull(created);
        assertEquals("C1", created.getId());
        assertEquals("Omar", created.getName());
        assertEquals(1, service.getAllCustomers().size());
        assertSame(created, service.getAllCustomers().get(0));
    }

    @Test
    void getAllCustomers_returnsAllAddedCustomers() {
        assertTrue(service.getAllCustomers().isEmpty());

        Customer c1 = service.createCustomer("C1", "Omar");
        Customer c2 = service.createCustomer("C2", "Ali");

        List<Customer> all = service.getAllCustomers();
        assertEquals(2, all.size());
        assertTrue(all.contains(c1));
        assertTrue(all.contains(c2));
    }

    @Test
    void getCustomerById_existingId_returnsCustomer() {
        Customer created = service.createCustomer("C1", "Omar");

        Customer found = service.getCustomerById("C1");

        assertSame(created, found);
    }

    @Test
    void getCustomerById_missingId_throwsException() {
        assertThrows(NoSuchElementException.class, () -> service.getCustomerById("MISSING"));
    }

    @Test
    void updateCustomer_existingId_updatesName() {
        Customer created = service.createCustomer("C1", "Old Name");

        Customer updated = service.updateCustomer("C1", "New Name");

        assertSame(created, updated);
        assertEquals("New Name", updated.getName());
        assertEquals("New Name", service.getCustomerById("C1").getName());
    }

    @Test
    void updateCustomer_missingId_throwsException() {
        assertThrows(NoSuchElementException.class, () -> service.updateCustomer("MISSING", "New Name"));
    }

    @Test
    void deleteCustomer_existingId_removesCustomer() {
        service.createCustomer("C1", "Omar");

        service.deleteCustomer("C1");

        assertTrue(service.getAllCustomers().isEmpty());
        assertThrows(NoSuchElementException.class, () -> service.getCustomerById("C1"));
    }

    @Test
    void deleteCustomer_missingId_throwsException() {
        assertThrows(NoSuchElementException.class, () -> service.deleteCustomer("MISSING"));
    }
}