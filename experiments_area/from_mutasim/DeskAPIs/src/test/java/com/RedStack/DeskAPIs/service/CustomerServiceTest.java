package com.RedStack.DeskAPIs.service;

import com.RedStack.DeskAPIs.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    // --- CREATE ---
    @Test
    void registerCustomer_validName_createsCustomer() {
        Customer customer = customerService.registerCustomer("Mutasim");
        assertNotNull(customer);
        assertEquals("Mutasim", customer.name);
        assertEquals(1, customerService.getAllCustomers().size());
    }

    @Test
    void registerCustomer_validName_generatesId() {
        Customer customer = customerService.registerCustomer("Mutasim");
        assertNotNull(customer.id);
        assertEquals("c1", customer.id);
    }

    // --- READ ---
    @Test
    void getAllCustomers_emptyList_returnsEmptyList() {
        assertTrue(customerService.getAllCustomers().isEmpty());
    }

    @Test
    void getAllCustomers_existingCustomers_returnsAllCustomers() {
        customerService.registerCustomer("Mutasim");
        customerService.registerCustomer("Batman");
        assertEquals(2, customerService.getAllCustomers().size());
    }

    @Test
    void getSpecificCustomer_existingId_returnsCustomer() {
        Customer customer = customerService.registerCustomer("Mutasim");
        Customer found = customerService.getSpecificCustomer(customer.id);
        assertSame(customer, found);
    }

    @Test
    void getSpecificCustomer_unknownId_returnsNull() {
        Customer customer = customerService.getSpecificCustomer("c999");
        assertNull(customer);
    }

    // --- CUSTOMER EXISTENCE ---
    @Test
    void customerExists_existingId_returnsTrue() {
        Customer customer = customerService.registerCustomer("Mutasim");
        assertTrue(customerService.customerExists(customer.id));
    }

    @Test
    void customerExists_unknownId_returnsFalse() {
        assertFalse(customerService.customerExists("c999"));
    }
}