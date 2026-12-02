package com.redstack.serviceunittests.service;

import com.redstack.serviceunittests.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    // ---------- READ ----------

    @Test
    void getAllCustomers_emptyList_returnsEmptyList() {

        assertTrue(customerService.getAllCustomers().isEmpty());
    }

    @Test
    void getCustomerById_existingId_returnsCustomer() {

        Customer customer = new Customer("c1", "Sara");
        customerService.addCustomer(customer);

        Customer result = customerService.getCustomerById("c1");

        assertNotNull(result);
        assertEquals("Sara", result.getName());
    }

    @Test
    void getCustomerById_unknownId_returnsNull() {

        Customer result = customerService.getCustomerById("c99");

        assertNull(result);
    }

    // ---------- CREATE ----------

    @Test
    void addCustomer_newCustomer_addsToList() {

        Customer customer = new Customer("c1", "Sara");

        Customer result = customerService.addCustomer(customer);

        assertSame(customer, result);
        assertEquals(1, customerService.getAllCustomers().size());
    }
}
