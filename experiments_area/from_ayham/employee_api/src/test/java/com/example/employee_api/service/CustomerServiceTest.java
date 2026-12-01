package com.example.employee_api.Service;

// .\mvnw.cmd test

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.employee_api.Exceptions.CustomerNotFoundException;
import com.example.employee_api.Model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    // ---------- CREATE ----------

    @Test
    void create_customer_addsAndReturnsCustomer() {
        Customer customer = customer("customer-1", "Ayham");

        assertSame(customer, customerService.create(customer));
        assertSame(customer, customerService.getAll().get(0));
    }

    // ---------- READ ----------

    @Test
    void getAll_emptyService_returnsEmptyList() {
        assertTrue(customerService.getAll().isEmpty());
    }

    @Test
    void findById_existingId_returnsSameCustomer() {
        Customer customer = customer("customer-1", "Ayham");
        customerService.create(customer);

        assertSame(customer, customerService.findById("customer-1"));
    }

    @Test
    void findById_unknownId_throws() {
        assertThrows(CustomerNotFoundException.class, () -> customerService.findById("unknown"));
    }

    @Test
    void exists_customerId_reportsPresence() {
        customerService.create(customer("customer-1", "Ayham"));

        assertTrue(customerService.exists("customer-1"));
        assertFalse(customerService.exists("unknown"));
    }

    // ---------- UPDATE ----------

    @Test
    void update_existingId_changesNameAndReturnsSameCustomer() {
        Customer original = customer("customer-1", "Ayham");
        customerService.create(original);
        Customer incoming = customer("customer-2", "Ahmed");

        assertSame(original, customerService.update("customer-1", incoming));
        assertEquals("Ahmed", original.name);
        assertEquals("customer-1", original.id);
    }

    @Test
    void update_unknownId_throws() {
        assertThrows(CustomerNotFoundException.class,() -> customerService.update("unknown", customer("unknown", "Ayham")));
    }

    // ---------- DELETE ----------

    @Test
    void delete_existingId_removesCustomer() {
        customerService.create(customer("customer-1", "Ayham"));

        customerService.delete("customer-1");

        assertTrue(customerService.getAll().isEmpty());
        assertFalse(customerService.exists("customer-1"));
    }

    @Test
    void delete_unknownId_throws() {
        assertThrows(CustomerNotFoundException.class,() -> customerService.delete("unknown"));
    }

    private static Customer customer(String id, String name) {
        Customer customer = new Customer();
        customer.id = id;
        customer.name = name;
        return customer;
    }
}
