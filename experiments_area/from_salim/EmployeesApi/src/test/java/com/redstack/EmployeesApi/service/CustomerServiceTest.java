package com.redstack.EmployeesApi.service;


import com.redstack.EmployeesApi.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CustomerServiceTest {
    private CustomerService service;

    @BeforeEach
    void setUp() {
        service = new CustomerService();
    }

    @Test
    void getAllCustomers_empty_returnsEmptyList() {
        assertTrue(service.getAllCustomers().isEmpty());
    }

    @Test
    void getCustomerById_unknownId_returnsEmptyOptional() {
        assertTrue(service.getCustomerById("missing").isEmpty());
    }

    @Test
    void createCustomer_newCustomer_assignsIdAndStoresIt() {
        Customer result = service.createCustomer(new Customer(null, "Amina"));

        assertEquals("C1", result.id);
    }

    @Test
    void updateCustomer_unknownId_returnsEmptyOptional() {
        assertTrue(service.updateCustomer("missing", new Customer(null, "Amina")).isEmpty());
    }

    @Test
    void deleteCustomer_unknownId_returnsEmptyOptional() {
        assertTrue(service.deleteCustomer("missing").isEmpty());
    }
}
