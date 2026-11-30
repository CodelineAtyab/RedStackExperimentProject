
package com.example.Service;


import Service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    public void setUp() {
        customerService = new CustomerService();
    }

    @Test
    public void getCustomerById_existingId_returnsCustomer() {
        Customer customer = new Customer();
        customer.id = "1";
        customer.name = "John";

        customerService.alCustomer.add(customer);

        assertTrue(customerService.getCustomerById("1").isPresent());
        assertEquals("John", customerService.getCustomerById("1").get().name);
    }

    @Test
    public void getCustomerById_nonExistingId_returnsEmpty() {
        assertTrue(customerService.getCustomerById("999").isEmpty());
    }

    @Test
    public void registerNewCustomer_validCustomer_addsCustomer() {
        Customer customer = new Customer();
        customer.name = "John";

        Customer result = customerService.registerNewCustomer(customer);

        assertEquals(1, customerService.alCustomer.size());
        assertSame(customer, result);
        assertNotNull(customer.id);
        assertTrue(customerService.getCustomerById(customer.id).isPresent());
    }
}
