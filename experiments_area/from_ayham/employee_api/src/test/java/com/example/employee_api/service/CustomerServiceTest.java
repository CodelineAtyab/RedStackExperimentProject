package com.example.employee_api.Service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.example.employee_api.Exceptions.CustomerNotFoundException;
import com.example.employee_api.Model.Customer;
import com.example.employee_api.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomerServiceTest {
    private CustomerRepository customerRepository;
    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepository.class);
        customerService = new CustomerService(customerRepository);
    }

    @Test
    void findById_existingId_returnsCustomerFromRepository() {
        Customer customer = new Customer();
        customer.id = "customer-1";
        when(customerRepository.findById("customer-1")).thenReturn(Optional.of(customer));

        assertSame(customer, customerService.findById("customer-1"));
    }

    @Test
    void findById_unknownId_throwsNotFound() {
        when(customerRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.findById("unknown"));
    }

    @Test
    void create_savesCustomerThroughRepository() {
        Customer customer = new Customer();
        when(customerRepository.save(customer)).thenReturn(customer);

        assertSame(customer, customerService.create(customer));
        verify(customerRepository).save(customer);
    }
}
