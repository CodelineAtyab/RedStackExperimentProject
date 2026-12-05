package com.example.empapi.service;

import com.example.empapi.model.Customer;
import com.example.empapi.repository.CustomerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createSavesTheCustomer() {
        Customer customer = new Customer("Sara");
        when(customerRepository.save(customer)).thenReturn(customer);

        Customer saved = customerService.create(customer);

        assertEquals("Sara", saved.getName());
        verify(customerRepository).save(customer);
    }

    @Test
    void findByIdReturnsTheCustomer() {
        Customer customer = new Customer("Sara");
        when(customerRepository.findById("id1")).thenReturn(Optional.of(customer));

        assertSame(customer, customerService.findById("id1"));
    }

    @Test
    void findByIdReturnsNullWhenMissing() {
        when(customerRepository.findById("missing")).thenReturn(Optional.empty());

        assertNull(customerService.findById("missing"));
    }

    @Test
    void updateChangesTheName() {
        Customer customer = new Customer("Sara");
        when(customerRepository.findById("id1")).thenReturn(Optional.of(customer));

        Customer updated = customerService.update("id1", "Sara2");

        assertEquals("Sara2", updated.getName());
        verify(customerRepository).save(customer);
    }

    @Test
    void updateReturnsNullWhenMissing() {
        when(customerRepository.findById("missing")).thenReturn(Optional.empty());

        assertNull(customerService.update("missing", "Name"));
    }

    @Test
    void deleteReturnsFalseWhenMissing() {
        when(customerRepository.existsById("missing")).thenReturn(false);

        assertFalse(customerService.delete("missing"));
        verify(customerRepository, never()).deleteById("missing");
    }

    @Test
    void deleteRemovesTheCustomer() {
        when(customerRepository.existsById("id1")).thenReturn(true);

        assertTrue(customerService.delete("id1"));
        verify(customerRepository).deleteById("id1");
    }
}