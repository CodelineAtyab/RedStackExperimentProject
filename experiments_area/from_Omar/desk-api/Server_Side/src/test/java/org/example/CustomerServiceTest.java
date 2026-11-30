package org.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    // ---------- CREATE ----------

    @Test
    void createCustomer_validInput_addsCustomerToList() {
        Customer created = customerService.createCustomer("C1", "Omar");

        assertNotNull(created);
        assertEquals("C1", created.id());
        assertEquals("Omar", created.name());
        assertEquals(1, customerService.getAllCustomers().size());
    }

    // ---------- READ ----------

    @Test
    void getAllCustomers_whenEmpty_returnsEmptyList() {
        List<Customer> customers = customerService.getAllCustomers();

        assertNotNull(customers);
        assertTrue(customers.isEmpty());
    }

    @Test
    void getCustomerById_existingId_returnsSameCustomer() {
        Customer created = customerService.createCustomer("C1", "Omar");

        Customer found = customerService.getCustomerById("C1");

        assertSame(created, found);
    }

    @Test
    void getCustomerById_unknownId_throwsNoSuchElementException() {
        assertThrows(NoSuchElementException.class, () -> customerService.getCustomerById("UNKNOWN"));
    }

    // ---------- UPDATE ----------

    @Test
    void updateCustomer_existingId_updatesNameAndKeepsId() {
        customerService.createCustomer("C1", "Old Name");

        Customer updated = customerService.updateCustomer("C1", "New Name");

        assertNotNull(updated);
        assertEquals("C1", updated.id());
        assertEquals("New Name", updated.name());
    }

    @Test
    void updateCustomer_unknownId_throwsNoSuchElementException() {
        assertThrows(
                NoSuchElementException.class,
                () -> customerService.updateCustomer("UNKNOWN", "New Name")
        );
    }

    // ---------- DELETE ----------

    @Test
    void deleteCustomer_existingId_removesCustomer() {
        customerService.createCustomer("C1", "Omar");

        assertDoesNotThrow(() -> customerService.deleteCustomer("C1"));
        assertTrue(customerService.getAllCustomers().isEmpty());
    }

    @Test
    void deleteCustomer_unknownId_throwsNoSuchElementException() {
        assertThrows(NoSuchElementException.class, () -> customerService.deleteCustomer("UNKNOWN"));
    }
}