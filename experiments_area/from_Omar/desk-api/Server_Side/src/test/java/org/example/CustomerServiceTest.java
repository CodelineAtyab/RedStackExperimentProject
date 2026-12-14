package org.example;

import org.example.repository.CustomerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    private CustomerService service;

    @BeforeEach
    void setUp() {
        service = new CustomerService(customerRepository);
    }

    @Test
    void createCustomer_addsAndReturnsCustomer() {
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> {
            Customer c = invocation.getArgument(0);
            if (c.getId() == null) {
                c.setId("uuid-1");
            }
            return c;
        });

        Customer created = service.createCustomer(null, "Omar");

        assertNotNull(created);
        assertEquals("uuid-1", created.getId());
        assertEquals("Omar", created.getName());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void getAllCustomers_returnsAllAddedCustomers() {
        Customer c1 = new Customer("uuid-1", "Omar");
        Customer c2 = new Customer("uuid-2", "Ali");
        when(customerRepository.findAll()).thenReturn(List.of(c1, c2));

        List<Customer> all = service.getAllCustomers();

        assertEquals(2, all.size());
        assertTrue(all.contains(c1));
        assertTrue(all.contains(c2));
    }

    @Test
    void getCustomerById_existingId_returnsCustomer() {
        Customer c1 = new Customer("uuid-1", "Omar");
        when(customerRepository.findById("uuid-1")).thenReturn(Optional.of(c1));

        Customer found = service.getCustomerById("uuid-1");

        assertEquals("uuid-1", found.getId());
        assertEquals("Omar", found.getName());
    }

    @Test
    void getCustomerById_missingId_throwsException() {
        when(customerRepository.findById("MISSING")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.getCustomerById("MISSING"));
    }

    @Test
    void updateCustomer_existingId_updatesName() {
        Customer existing = new Customer("uuid-1", "Old Name");
        when(customerRepository.findById("uuid-1")).thenReturn(Optional.of(existing));
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Customer updated = service.updateCustomer("uuid-1", "New Name");

        assertEquals("uuid-1", updated.getId());
        assertEquals("New Name", updated.getName());
        verify(customerRepository).save(existing);
    }

    @Test
    void updateCustomer_missingId_throwsException() {
        when(customerRepository.findById("MISSING")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> service.updateCustomer("MISSING", "New Name"));
    }

    @Test
    void deleteCustomer_existingId_removesCustomer() {
        when(customerRepository.existsById("uuid-1")).thenReturn(true);

        service.deleteCustomer("uuid-1");

        verify(customerRepository).deleteById("uuid-1");
    }

    @Test
    void deleteCustomer_missingId_throwsException() {
        when(customerRepository.existsById("MISSING")).thenReturn(false);

        assertThrows(NoSuchElementException.class, () -> service.deleteCustomer("MISSING"));
        verify(customerRepository, never()).deleteById(anyString());
    }
}