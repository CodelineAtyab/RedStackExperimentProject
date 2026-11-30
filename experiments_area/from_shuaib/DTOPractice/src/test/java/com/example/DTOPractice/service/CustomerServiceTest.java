package com.example.DTOPractice.service;

import com.example.DTOPractice.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
}