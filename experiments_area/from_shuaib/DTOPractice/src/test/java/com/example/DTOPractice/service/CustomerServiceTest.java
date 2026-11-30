package com.example.DTOPractice.service;

import com.example.DTOPractice.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }


    @Test
    void create_validName_returnsCustomerWithThatName() {
        Customer customer = customerService.create("Sara");

        assertNotNull(customer);
        assertEquals("Sara", customer.getName());
    }

    @Test
    void create_firstCustomer_getsIdC1() {
        Customer customer = customerService.create("Sara");

        assertEquals("c1", customer.getId());
    }

    @Test
    void create_secondCustomer_getsIdC2() {
        customerService.create("Sara");
        Customer second = customerService.create("Omar");

        assertEquals("c2", second.getId());
    }

    @Test
    void create_twoCustomers_haveDifferentIds() {
        Customer first = customerService.create("Sara");
        Customer second = customerService.create("Omar");

        assertNotEquals(first.getId(), second.getId());
    }

    @Test
    void create_newCustomer_idStartsWithC() {
        Customer customer = customerService.create("Sara");

        assertTrue(customer.getId().startsWith("c"));
    }


    @Test
    void findAll_noCustomers_returnsEmptyList() {
        List<Customer> all = customerService.findAll();

        assertTrue(all.isEmpty());
    }

    @Test
    void findAll_twoCustomers_returnsBoth() {
        customerService.create("Sara");
        customerService.create("Omar");

        assertEquals(2, customerService.findAll().size());
    }


    @Test
    void findById_existingId_returnsSameObject() {
        Customer created = customerService.create("Sara");

        Customer found = customerService.findById("c1");

        assertSame(created, found);
    }

    @Test
    void findById_twoCustomers_returnsTheRightOne() {
        customerService.create("Sara");
        customerService.create("Omar");

        Customer found = customerService.findById("c2");

        assertEquals("Omar", found.getName());
    }

    @Test
    void findById_unknownId_returnsNull() {
        assertNull(customerService.findById("99"));
    }


    @Test
    void update_existingId_changesName() {
        Customer created = customerService.create("Sara");

        Customer updated = customerService.update("c1", "Sara Ali");

        assertSame(created, updated);
        assertEquals("c1", updated.getId());
        assertEquals("Sara Ali", updated.getName());
    }

    @Test
    void update_unknownId_returnsNull() {
        assertNull(customerService.update("99", "X"));
    }


    @Test
    void delete_existingId_returnsTrueAndRemovesIt() {
        customerService.create("Sara");

        assertTrue(customerService.delete("c1"));
        assertNull(customerService.findById("c1"));
    }

    @Test
    void delete_unknownId_returnsFalse() {
        assertFalse(customerService.delete("99"));
    }

    @Test
    void deleteAll_withCustomers_emptiesTheList() {
        customerService.create("Sara");
        customerService.create("Omar");

        customerService.deleteAll();

        assertTrue(customerService.findAll().isEmpty());
    }
}