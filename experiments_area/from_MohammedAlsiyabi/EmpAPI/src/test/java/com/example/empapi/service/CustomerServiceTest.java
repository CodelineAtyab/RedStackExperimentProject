package com.example.empapi.service;

import com.example.empapi.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        // plain new, no Spring: every test starts with an empty service
        customerService = new CustomerService();
    }

    // ---------- CREATE ----------

    @Test
    void create_firstCustomer_assignsIdC1() {
        Customer saved = customerService.create(new Customer("Sara"));

        assertNotNull(saved.getId());
        assertEquals("c1", saved.getId());
    }

    @Test
    void create_twoCustomers_assignDifferentIds() {
        Customer first = customerService.create(new Customer("Sara"));
        Customer second = customerService.create(new Customer("Omar"));

        assertEquals("c1", first.getId());
        assertEquals("c2", second.getId());
        assertNotSame(first, second);
    }

    @Test
    void create_customer_keepsTheName() {
        Customer saved = customerService.create(new Customer("Sara"));

        assertEquals("Sara", saved.getName());
    }

    // ---------- READ ONE ----------

    @Test
    void findById_existingId_returnsTheSameObject() {
        Customer saved = customerService.create(new Customer("Sara"));

        Customer found = customerService.findById("c1");

        assertSame(saved, found);
    }

    @Test
    void findById_unknownId_returnsNull() {
        Customer found = customerService.findById("99");

        assertNull(found);
    }
}
