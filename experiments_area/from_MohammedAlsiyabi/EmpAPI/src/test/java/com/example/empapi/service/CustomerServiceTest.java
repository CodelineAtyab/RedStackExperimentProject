package com.example.empapi.service;

import com.example.empapi.enums.FeedbackType;
import com.example.empapi.model.Customer;
import com.example.empapi.model.Feedback;
import com.example.empapi.repository.CustomerRepository;
import com.example.empapi.repository.FeedbackRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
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

    @Mock
    private FeedbackRepository feedbackRepository;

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
    void findByCodeReturnsTheMatchingCustomer() {
        Customer noor = new Customer("Noor");
        noor.setCode("C002");
        when(customerRepository.findByCode("C002")).thenReturn(noor);

        assertSame(noor, customerService.findByCode("C002"));
    }

    @Test
    void findByCodeReturnsNullWhenMissing() {
        when(customerRepository.findByCode("C999")).thenReturn(null);

        assertNull(customerService.findByCode("C999"));
    }

    @Test
    void searchByNameReturnsTheMatchingCustomers() {
        Customer sara = new Customer("Sara");
        when(customerRepository.searchByNameContaining("sa")).thenReturn(List.of(sara));

        List<Customer> result = customerService.searchByName("sa");

        assertEquals(1, result.size());
        assertSame(sara, result.get(0));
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
    void deleteRemovesTheCustomerAndTheirFeedback() {
        Customer sara = new Customer("Sara");
        sara.setId("id1");
        Customer noor = new Customer("Noor");
        noor.setId("id2");
        Feedback saraFeedback = new Feedback(sara, "Great", 5, FeedbackType.PRAISE);
        Feedback noorFeedback = new Feedback(noor, "Slow", 2, FeedbackType.COMPLAIN);
        when(customerRepository.existsById("id1")).thenReturn(true);
        when(feedbackRepository.findAll()).thenReturn(List.of(saraFeedback, noorFeedback));

        assertTrue(customerService.delete("id1"));

        verify(feedbackRepository).deleteAll(List.of(saraFeedback));
        verify(customerRepository).deleteById("id1");
    }
}