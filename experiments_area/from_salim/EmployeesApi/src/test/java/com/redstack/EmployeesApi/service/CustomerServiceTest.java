package com.redstack.EmployeesApi.service;

import com.redstack.EmployeesApi.model.Customer;
import com.redstack.EmployeesApi.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerServiceTest {
    private CustomerRepository customerRepository;
    private CustomerService service;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepository.class);
        service = new CustomerService(customerRepository);
    }

    @Test
    void getAllCustomers_empty_returnsEmptyList() {
        when(customerRepository.findAll()).thenReturn(List.of());

        assertTrue(service.getAllCustomers().isEmpty());
    }

    @Test
    void getCustomerById_unknownId_returnsEmptyOptional() {
        when(customerRepository.findById("missing"))
                .thenReturn(Optional.empty());

        assertTrue(service.getCustomerById("missing").isEmpty());
    }

    @Test
    void createCustomer_newCustomer_savesAndReturnsIt() {
        Customer customer = new Customer("Amina");
        when(customerRepository.save(customer)).thenReturn(customer);

        Customer result = service.createCustomer(customer);

        assertSame(customer, result);
        verify(customerRepository).save(customer);
    }

    @Test
    void updateCustomer_unknownId_returnsEmptyOptional() {
        when(customerRepository.findById("missing"))
                .thenReturn(Optional.empty());

        assertTrue(
                service.updateCustomer("missing", new Customer("Amina")).isEmpty()
        );
    }

    @Test
    void deleteCustomer_unknownId_returnsEmptyOptional() {
        when(customerRepository.findById("missing"))
                .thenReturn(Optional.empty());

        assertTrue(service.deleteCustomer("missing").isEmpty());
        verify(customerRepository, never()).delete(any(Customer.class));
    }
}