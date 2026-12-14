package com.redstack.employeeApi.services;

import com.redstack.employeeApi.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerServiceTest {
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }
    // create
    @Test
    void addCustomer_validCustomer_addsCustomer() {
        Customer customer = new Customer(null, "Sara");
        Customer result = customerService.addCustomer(customer);
        assertNotNull(result.getId());
        assertEquals(1, customerService.getCustomers().size());
    }
    // read
    @Test
    void getCustomers_customersExist_returnsAllCustomers() {
        Customer customer1 = new Customer(null, "Sara");
        Customer customer2 = new Customer(null, "Reham");
        customerService.addCustomer(customer1);
        customerService.addCustomer(customer2);
        assertEquals(2, customerService.getCustomers().size());
    }
    @Test
    void getCustomerById_existingId_returnsCustomer() {
        Customer customer = new Customer(null, "Sara");
        customerService.addCustomer(customer);
        Customer result = customerService.getCustomerById("1");
        assertNotNull(result);
        assertEquals("Sara", result.getName());
    }
    @Test
    void getCustomerById_unknownId_returnsNull() {
        Customer result = customerService.getCustomerById("99");
        assertNull(result);
    }
    // update
    @Test
    void updateCustomer_existingId_updatesCustomerName() {
        Customer customer = new Customer(null, "Sara");
        customerService.addCustomer(customer);
        Customer updatedCustomer = new Customer(null, "Reham");
        Customer result = customerService.updateCustomer("1", updatedCustomer);
        assertEquals("Reham", result.getName());
    }
    //delete
    @Test
    void deleteCustomer_existingId_returnsTrue() {
        Customer customer = new Customer(null, "Sara");
        customerService.addCustomer(customer);
        boolean result = customerService.deleteCustomer("1");
        assertTrue(result);
        assertTrue(customerService.getCustomers().isEmpty());
    }
    @Test
    void deleteCustomer_unknownId_returnsFalse() {
        boolean result = customerService.deleteCustomer("99");

        assertFalse(result);
    }
    @Test
    void customerExists_existingId_returnsTrue() {
        Customer customer = new Customer(null, "Sara");
        customerService.addCustomer(customer);

        assertTrue(customerService.customerExists("1"));
    }
    @Test
    void customerExists_unknownId_returnsFalse() {
        assertFalse(customerService.customerExists("99"));
    }
}
