package com.SpringCustomer.feedback.services;

import com.SpringCustomer.feedback.models.Customer;
import com.SpringCustomer.feedback.repository.CustomerRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    // Helper method to create customers
    private Customer createCustomer(String name) {
        Customer customer = new Customer();
        customer.setName(name);
        return customer;
    }

    // ---------- CREATE ----------

    @Test
    void registerCustomer_validCustomer_savesCustomer() {

        // Arrange
        Customer customer = createCustomer("Sara");

        when(customerRepository.save(customer))
                .thenReturn(customer);

        // Act
        Customer registeredCustomer =
                customerService.registerCustomer(customer);

        // Assert
        assertNotNull(registeredCustomer);
        assertEquals("Sara", registeredCustomer.getName());
        assertSame(customer, registeredCustomer);

        verify(customerRepository).save(customer);
    }

    @Test
    void registerCustomer_multipleCustomers_savesBoth() {

        // Arrange
        Customer firstCustomer = createCustomer("Sara");
        Customer secondCustomer = createCustomer("Ahmed");

        // Act
        customerService.registerCustomer(firstCustomer);
        customerService.registerCustomer(secondCustomer);

        // Assert
        verify(customerRepository).save(firstCustomer);
        verify(customerRepository).save(secondCustomer);
    }

    // ---------- READ ----------

    @Test
    void getAllCustomers_twoCustomers_returnsBoth() {

        // Arrange
        Customer firstCustomer = createCustomer("Sara");
        Customer secondCustomer = createCustomer("Ahmed");

        when(customerRepository.findAll())
                .thenReturn(List.of(firstCustomer, secondCustomer));

        // Act
        List<Customer> customers =
                customerService.getAllCustomers();

        // Assert
        assertEquals(2, customers.size());
        assertTrue(customers.contains(firstCustomer));
        assertTrue(customers.contains(secondCustomer));
    }

    @Test
    void getCustomerSpecificName_searchTerm_returnsMatchingCustomers() {

        Customer customer = createCustomer("Sara");
        when(customerRepository.findByNameContainingIgnoreCase("sar"))
                .thenReturn(List.of(customer));

        List<Customer> customers =
                customerService.getCustomerSpecificName("sar");

        assertEquals(List.of(customer), customers);
        verify(customerRepository).findByNameContainingIgnoreCase("sar");
    }

    @Test
    void getSpecificCustomer_existingId_returnsCustomer() {

        // Arrange
        String id = "customer-uuid";
        Customer customer = createCustomer("Sara");

        when(customerRepository.findById(id))
                .thenReturn(Optional.of(customer));

        // Act
        Customer fetchedCustomer =
                customerService.getSpecificCustomer(id);

        // Assert
        assertNotNull(fetchedCustomer);
        assertSame(customer, fetchedCustomer);
    }

    @Test
    void getSpecificCustomer_unknownId_returnsNull() {

        // Arrange
        String id = "unknown-id";

        when(customerRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act
        Customer fetchedCustomer =
                customerService.getSpecificCustomer(id);

        // Assert
        assertNull(fetchedCustomer);
    }

    // ---------- UPDATE ----------

    @Test
    void updateExistingCustomer_existingId_updatesName() {

        // Arrange
        String id = "customer-uuid";

        Customer customer = createCustomer("Sara");
        Customer incomingCustomerObj = createCustomer("Noor");

        when(customerRepository.findById(id))
                .thenReturn(Optional.of(customer));

        when(customerRepository.save(customer))
                .thenReturn(customer);

        // Act
        Customer updatedCustomer =
                customerService.updateExistingCustomer(
                        id, incomingCustomerObj);

        // Assert
        assertNotNull(updatedCustomer);
        assertEquals("Noor", updatedCustomer.getName());
        assertSame(customer, updatedCustomer);

        verify(customerRepository).save(customer);
    }

    @Test
    void updateExistingCustomer_unknownId_throwsException() {

        // Arrange
        String id = "unknown-id";
        Customer incomingCustomerObj = createCustomer("Noor");

        when(customerRepository.findById(id))
                .thenReturn(Optional.empty());

        // Act and Assert
        assertThrows(NullPointerException.class,
                () -> customerService.updateExistingCustomer(
                        id, incomingCustomerObj));

        verify(customerRepository, never()).save(any());
    }

    // ---------- DELETE ----------

    @Test
    void deleteSpecific_validId_callsDeleteById() {

        // Arrange
        String id = "customer-uuid";

        // Act
        boolean deleted = customerService.deleteSpecific(id);

        // Assert
        assertTrue(deleted);

        verify(customerRepository).deleteById(id);
    }

    @Test
    void deleteAll_customers_deletesAllCustomers() {

        // Act
        boolean deleted = customerService.deleteAll();

        // Assert
        assertTrue(deleted);

        verify(customerRepository).deleteAll();
    }

    // ---------- CHECK EXISTENCE ----------

    @Test
    void customerExists_existingId_returnsTrue() {

        // Arrange
        String id = "customer-uuid";

        when(customerRepository.existsById(id))
                .thenReturn(true);

        // Act
        boolean exists = customerService.customerExists(id);

        // Assert
        assertTrue(exists);
    }

    @Test
    void customerExists_unknownId_returnsFalse() {

        // Arrange
        String id = "unknown-id";

        when(customerRepository.existsById(id))
                .thenReturn(false);

        // Act
        boolean exists = customerService.customerExists(id);

        // Assert
        assertFalse(exists);
    }

    @Test
    void customerExists_nullId_returnsFalse() {

        // Act
        boolean exists = customerService.customerExists(null);

        // Assert
        assertFalse(exists);

        verify(customerRepository, never()).existsById(any());
    }
}