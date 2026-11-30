package org.example.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.example.Customer;
import org.example.services.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();   // fresh, empty service, no Spring
    }

    // CREATE

    @Test
    void create_newCustomer_addsToList() {
        customerService.create(new Customer("c1", "Sara"));

        assertEquals(1, customerService.getAll().size());
    }

    @Test
    void create_newCustomer_returnsSameObject() {
        Customer customer = new Customer("c1", "Sara");

        Customer result = customerService.create(customer);

        assertSame(customer, result);
    }

    //  READ ALL

    @Test
    void getAll_noCustomers_returnsEmptyList() {
        assertTrue(customerService.getAll().isEmpty());
    }

    @Test
    void getAll_twoCustomersCreated_returnsBoth() {
        customerService.create(new Customer("c1", "Sara"));
        customerService.create(new Customer("c2", "Omar"));

        assertEquals(2, customerService.getAll().size());
    }

    // ---------- READ ONE ----------

    @Test
    void getOne_existingId_returnsCustomer() {
        Customer customer = customerService.create(new Customer("c1", "Sara"));

        Optional<Customer> result = customerService.getOne("c1");

        assertTrue(result.isPresent());
        assertSame(customer, result.get());
    }

    @Test
    void getOne_unknownId_returnsEmpty() {
        customerService.create(new Customer("c1", "Sara"));

        Optional<Customer> result = customerService.getOne("99");

        assertTrue(result.isEmpty());
    }

    // update and deleteOne do not exist in CustomerService yet (still a TODO),
    // so there is nothing to test for them.
}