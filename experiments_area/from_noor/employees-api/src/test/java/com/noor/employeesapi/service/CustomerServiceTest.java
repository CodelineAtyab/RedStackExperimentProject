package com.noor.employeesapi.service;

import com.noor.employeesapi.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    @Test
    void getAllCustomers_emptyList_returnsEmptyList() {
        assertTrue(customerService.getAllCustomers().isEmpty());
    }

    @Test
    void addCustomer_newCustomer_returnsTrue() {
        Customer customer = new Customer("1", "Ali", "ali@gmail.com");

        assertTrue(customerService.addCustomer(customer));
    }

    @Test
    void getCustomerById_existingId_returnsCustomer() {
        Customer customer = new Customer("1", "Ali", "ali@gmail.com");
        customerService.addCustomer(customer);

        assertSame(customer, customerService.getCustomerById("1"));
    }

    @Test
    void getCustomerById_unknownId_returnsNull() {
        assertEquals(null, customerService.getCustomerById("99"));
    }

    @Test
    void addCustomer_duplicateId_returnsFalse() {
        Customer customer = new Customer("1", "Ali", "ali@gmail.com");
        customerService.addCustomer(customer);

        Customer duplicate = new Customer("1", "Ahmed", "ahmed@gmail.com");

        assertEquals(false, customerService.addCustomer(duplicate));
    }

    @Test
    void updateCustomer_existingId_updatesCustomer() {
        Customer customer = new Customer("1", "Ali", "ali@gmail.com");
        customerService.addCustomer(customer);

        Customer updated = new Customer("1", "Ahmed", "ahmed@gmail.com");
        Customer result = customerService.updateCustomer("1", updated);

        assertNotNull(result);
        assertEquals("Ahmed", result.getName());
        assertEquals("ahmed@gmail.com", result.getEmail());
    }

    @Test
    void deleteCustomer_existingId_returnsTrue() {
        Customer customer = new Customer("1", "Ali", "ali@gmail.com");
        customerService.addCustomer(customer);

        assertTrue(customerService.deleteCustomer("1"));
    }
}