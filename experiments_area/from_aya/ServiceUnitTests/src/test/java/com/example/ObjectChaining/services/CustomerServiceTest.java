package com.example.ObjectChaining.services;

import com.example.ObjectChaining.model.Customer;
import com.example.ObjectChaining.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {

    private CustomerService customerService;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
        customer = new Customer();
        customer.setName("Aya");
    }

    @Test
    void addCustomer_newCustomer_returnsCustomerWithId() {
        Customer result = customerService.addCustomer(customer);

        assertNotNull(result.getId());
        assertEquals("c1", result.getId());
        assertSame(customer, result);
        assertEquals(1, customerService.getAllCustomers().size());
    }

    @Test
    void getAllCustomers_customersExist_returnsAllCustomers() {
        customerService.addCustomer(customer);

        Customer secondCustomer = new Customer();
        secondCustomer.setName("Sara");
        customerService.addCustomer(secondCustomer);

        assertEquals(2, customerService.getAllCustomers().size());
    }

    @Test
    void getCustomerById_existingId_returnsCustomer() {
        customerService.addCustomer(customer);

        Customer result = customerService.getCustomerById("c1");

        assertSame(customer, result);
        assertEquals("Aya", result.getName());
    }

    @Test
    void getCustomerById_unknownId_returnsNull() {
        Customer result = customerService.getCustomerById("c99");

        assertNull(result);
    }

    @Test
    void updateCustomer_existingId_updatesCustomerName() {
        customerService.addCustomer(customer);

        Customer updatedCustomer = new Customer();
        updatedCustomer.setName("Mona");

        Customer result = customerService.updateCustomer("c1", updatedCustomer);

        assertSame(customer, result);
        assertEquals("Mona", result.getName());
    }

    @Test
    void updateCustomer_unknownId_returnsNull() {
        Customer updatedCustomer = new Customer();
        updatedCustomer.setName("Mona");

        Customer result = customerService.updateCustomer("c99", updatedCustomer);

        assertNull(result);
    }

    @Test
    void deleteCustomer_existingId_removesCustomer() {
        customerService.addCustomer(customer);

        boolean result = customerService.deleteCustomer("c1");

        assertTrue(result);
        assertEquals(0, customerService.getAllCustomers().size());
    }

    @Test
    void deleteCustomer_unknownId_returnsFalse() {
        boolean result = customerService.deleteCustomer("c99");

        assertFalse(result);
    }
}
