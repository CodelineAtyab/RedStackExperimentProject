package com.SpringCustomer.feedback.services;

import com.SpringCustomer.feedback.models.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    // ---------- CREATE ----------

    @Test
    void registerCustomer_validCustomer_addsToList() {

        // Arrange
        Customer customer = new Customer(null, "Sara");

        // Act
        Customer registeredCustomer = customerService.registerCustomer(customer);

        // Assert
        assertNotNull(registeredCustomer);
        assertEquals("Sara", registeredCustomer.getName());
        assertSame(customer, registeredCustomer);
        assertEquals(1, customerService.getAllCustomers().size());
    }

    @Test
    void registerCustomer_multipleCustomers_generatesUniqueIds() {

        // Arrange
        Customer firstCustomer = new Customer(null, "Sara");
        Customer secondCustomer = new Customer(null, "Ahmed");

        // Act
        customerService.registerCustomer(firstCustomer);
        customerService.registerCustomer(secondCustomer);

        // Assert
        assertEquals("cus-1", firstCustomer.getId());
        assertEquals("cus-2", secondCustomer.getId());
    }

    // ---------- READ ----------

    @Test
    void getAllCustomers_twoCustomers_returnsBoth() {

        // Arrange
        customerService.registerCustomer(new Customer(null, "Sara"));
        customerService.registerCustomer(new Customer(null, "Ahmed"));

        // Act
        int size = customerService.getAllCustomers().size();

        // Assert
        assertEquals(2, size);
    }

    @Test
    void getSpecificCustomer_existingId_returnsCustomer() {

        // Arrange
        Customer customer = customerService.registerCustomer(
                new Customer(null, "Sara")
        );

        // Act
        Customer fetchedCustomer =
                customerService.getSpecificCustomer(customer.getId());

        // Assert
        assertNotNull(fetchedCustomer);
        assertSame(customer, fetchedCustomer);
    }

    @Test
    void getSpecificCustomer_unknownId_returnsNull() {

        // Act
        Customer fetchedCustomer =
                customerService.getSpecificCustomer("cus-99");

        // Assert
        assertNull(fetchedCustomer);
    }

    // ---------- UPDATE ----------

    @Test
    void updateExistingCustomer_existingId_updatesName() {

        // Arrange
        Customer customer = customerService.registerCustomer(
                new Customer(null, "Sara")
        );

        String originalId = customer.getId();

        Customer incomingCustomerObj = new Customer(null, "Noor");

        // Act
        Customer updatedCustomer = customerService.updateExistingCustomer(
                originalId, incomingCustomerObj
        );

        // Assert
        assertNotNull(updatedCustomer);
        assertEquals("Noor", updatedCustomer.getName());
        assertEquals(originalId, updatedCustomer.getId());
        assertSame(customer, updatedCustomer);
    }

    @Test
    void updateExistingCustomer_unknownId_returnsNull() {

        // Arrange
        Customer incomingCustomerObj = new Customer(null, "Noor");

        // Act
        Customer updatedCustomer = customerService.updateExistingCustomer(
                "cus-99", incomingCustomerObj
        );

        // Assert
        assertNull(updatedCustomer);
    }

    // ---------- DELETE ----------

    @Test
    void deleteSpecific_existingId_removesCustomer() {

        // Arrange
        Customer customer = customerService.registerCustomer(
                new Customer(null, "Sara")
        );

        // Act
        boolean deleted = customerService.deleteSpecific(customer.getId());

        // Assert
        assertTrue(deleted);
        assertTrue(customerService.getAllCustomers().isEmpty());
    }

    @Test
    void deleteSpecific_unknownId_returnsFalse() {

        // Act
        boolean deleted = customerService.deleteSpecific("cus-99");

        // Assert
        assertFalse(deleted);
    }

    @Test
    void deleteAll_populatedList_clearsList() {

        // Arrange
        customerService.registerCustomer(new Customer(null, "Sara"));
        customerService.registerCustomer(new Customer(null, "Ahmed"));

        // Act
        boolean deleted = customerService.deleteAll();

        // Assert
        assertTrue(deleted);
        assertTrue(customerService.getAllCustomers().isEmpty());
    }

    // ---------- CHECK EXISTENCE ----------

    @Test
    void customerExists_existingId_returnsTrue() {

        // Arrange
        Customer customer = customerService.registerCustomer(
                new Customer(null, "Sara")
        );

        // Act
        boolean exists = customerService.customerExists(customer.getId());

        // Assert
        assertTrue(exists);
    }

    @Test
    void customerExists_unknownId_returnsFalse() {

        // Act
        boolean exists = customerService.customerExists("cus-99");

        // Assert
        assertFalse(exists);
    }
}