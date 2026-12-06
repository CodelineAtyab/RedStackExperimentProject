package com.noor.employeesapi.service;

import com.noor.employeesapi.model.Customer;
import com.noor.employeesapi.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void getAllCustomers_emptyList_returnsEmptyList() {
        when(customerRepository.findAll()).thenReturn(List.of());

        assertTrue(customerService.getAllCustomers().isEmpty());
    }

    @Test
    void addCustomer_newCustomer_returnsTrue() {
        Customer customer = new Customer("Ali", "ali@gmail.com");

        assertTrue(customerService.addCustomer(customer));

        verify(customerRepository).save(customer);
    }

    @Test
    void getCustomerById_existingId_returnsCustomer() {
        Customer customer = new Customer("Ali", "ali@gmail.com");
        customer.setId("1");

        when(customerRepository.findById("1"))
                .thenReturn(Optional.of(customer));

        assertSame(customer, customerService.getCustomerById("1"));
    }

    @Test
    void getCustomerById_unknownId_returnsNull() {
        when(customerRepository.findById("99"))
                .thenReturn(Optional.empty());

        assertNull(customerService.getCustomerById("99"));
    }

    @Test
    void addCustomer_withId_clearsIdBeforeSaving() {
        Customer customer = new Customer("Ahmed", "ahmed@gmail.com");
        customer.setId("1");

        assertTrue(customerService.addCustomer(customer));

        assertNull(customer.getId());

        verify(customerRepository).save(customer);
    }

    @Test
    void updateCustomer_existingId_updatesCustomer() {
        Customer customer = new Customer("Ali", "ali@gmail.com");
        customer.setId("1");

        Customer updated = new Customer("Ahmed", "ahmed@gmail.com");

        when(customerRepository.findById("1"))
                .thenReturn(Optional.of(customer));

        when(customerRepository.save(customer))
                .thenReturn(customer);

        Customer result = customerService.updateCustomer("1", updated);

        assertNotNull(result);
        assertEquals("Ahmed", result.getName());
        assertEquals("ahmed@gmail.com", result.getEmail());

        verify(customerRepository).save(customer);
    }

    @Test
    void deleteCustomer_existingId_returnsTrue() {
        when(customerRepository.existsById("1")).thenReturn(true);

        assertTrue(customerService.deleteCustomer("1"));

        verify(customerRepository).deleteById("1");
    }

    @Test
    void getCustomerByEmail_existingEmail_returnsCustomer() {
        Customer customer = new Customer("Ali", "ali@gmail.com");

        when(customerRepository.findByEmail("ali@gmail.com"))
                .thenReturn(customer);

        assertSame(customer,
                customerService.getCustomerByEmail("ali@gmail.com"));
    }
}