package org.example.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.example.Customer;
import org.example.repo.CustomerRepository;
import org.example.services.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

class CustomerServiceTest {

    @InjectMocks
    private CustomerService customerService;

    @Mock
    private CustomerRepository customerRepository;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // ---------- CREATE ----------

    @Test
    void create_newCustomer_returnsSavedCustomer() {
        Customer customer = new Customer(null, "Sara");

        Mockito.when(customerRepository.save(Mockito.any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Customer result = customerService.create(customer);

        assertSame(customer, result);
        assertEquals("Sara", result.getName());
        Mockito.verify(customerRepository).save(customer);
    }

    // ---------- READ ALL ----------

    @Test
    void getAll_noCustomers_returnsEmptyList() {
        Mockito.when(customerRepository.findAll())
                .thenReturn(List.of());

        assertTrue(customerService.getAll().isEmpty());
    }

    @Test
    void getAll_twoCustomersCreated_returnsBoth() {
        List<Customer> customers = List.of(
                new Customer("c1", "Sara"),
                new Customer("c2", "Omar")
        );

        Mockito.when(customerRepository.findAll())
                .thenReturn(customers);

        assertEquals(2, customerService.getAll().size());
    }

    // ---------- READ ONE ----------

    @Test
    void getOne_existingId_returnsCustomer() {
        Customer customer = new Customer("c1", "Sara");

        Mockito.when(customerRepository.findById("c1"))
                .thenReturn(Optional.of(customer));

        Optional<Customer> result = customerService.getOne("c1");

        assertTrue(result.isPresent());
        assertSame(customer, result.get());
    }

    @Test
    void getOne_unknownId_returnsEmpty() {
        Mockito.when(customerRepository.findById("99"))
                .thenReturn(Optional.empty());

        Optional<Customer> result = customerService.getOne("99");

        assertTrue(result.isEmpty());
    }

    // ---------- UPDATE ----------

    @Test
    void update_existingId_updatesCustomerName() {
        Customer existing = new Customer("c1", "Sara");
        Customer updated = new Customer(null, "Sara Updated");

        Mockito.when(customerRepository.findById("c1"))
                .thenReturn(Optional.of(existing));

        Mockito.when(customerRepository.save(existing))
                .thenReturn(existing);

        Optional<Customer> result = customerService.update("c1", updated);

        assertTrue(result.isPresent());
        assertEquals("c1", result.get().getId());
        assertEquals("Sara Updated", result.get().getName());
    }

    @Test
    void update_unknownId_returnsEmpty() {
        Mockito.when(customerRepository.findById("99"))
                .thenReturn(Optional.empty());

        Optional<Customer> result = customerService.update(
                "99", new Customer(null, "Updated")
        );

        assertTrue(result.isEmpty());
    }

    // ---------- DELETE ----------

    @Test
    void deleteOne_existingId_returnsTrue() {
        Mockito.when(customerRepository.existsById("c1"))
                .thenReturn(true);

        boolean result = customerService.deleteOne("c1");

        assertTrue(result);
        Mockito.verify(customerRepository).deleteById("c1");
    }

    @Test
    void deleteOne_unknownId_returnsFalse() {
        Mockito.when(customerRepository.existsById("99"))
                .thenReturn(false);

        boolean result = customerService.deleteOne("99");

        assertFalse(result);
        Mockito.verify(customerRepository, Mockito.never())
                .deleteById("99");
    }
}