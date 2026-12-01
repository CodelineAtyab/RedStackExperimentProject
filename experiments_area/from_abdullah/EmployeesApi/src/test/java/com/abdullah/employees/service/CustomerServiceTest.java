package com.abdullah.employees.service;

import com.abdullah.employees.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    @Test
    void addCustomer_validCustomer_returnsSameCustomer() {
        Customer customer = customer("c1", "Sara");

        Customer created = customerService.addCustomer(customer);

        assertSame(customer, created);
    }

    @Test
    void getAllCustomers_twoCustomers_returnsBoth() {
        Customer sara = customerService.addCustomer(customer("c1", "Sara"));
        Customer ali = customerService.addCustomer(customer("c2", "Ali"));

        assertEquals(List.of(sara, ali), customerService.getAllCustomers());
    }

    @Test
    void getCustomer_knownId_returnsMatchingCustomer() {
        Customer customer = customerService.addCustomer(customer("c1", "Sara"));

        assertSame(customer, customerService.getCustomer("c1"));
    }

    @Test
    void getCustomer_unknownId_throwsNotFound() {
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> customerService.getCustomer("missing"));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void customerExists_knownId_returnsTrue() {
        customerService.addCustomer(customer("c1", "Sara"));

        assertTrue(customerService.customerExists("c1"));
    }

    @Test
    void customerExists_unknownId_returnsFalse() {
        assertFalse(customerService.customerExists("missing"));
    }

    @Test
    void updateCustomer_knownId_updatesNameAndKeepsId() {
        customerService.addCustomer(customer("c1", "Sara"));

        Customer updated = customerService.updateCustomer("c1", customer("c2", "Sarah"));

        assertEquals("Sarah", updated.name);
        assertEquals("c1", updated.id);
    }

    @Test
    void removeCustomer_knownId_removesCustomer() {
        customerService.addCustomer(customer("c1", "Sara"));

        customerService.removeCustomer("c1");

        assertFalse(customerService.customerExists("c1"));
    }

    private Customer customer(String id, String name) {
        Customer customer = new Customer();
        customer.id = id;
        customer.name = name;
        return customer;
    }
}
