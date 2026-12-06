package com.abdullah.employees.service;

import com.abdullah.employees.Customer;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.jpa.show-sql=false"})
@Import({CustomerService.class})
class CustomerServiceTest {

    @Autowired
    private CustomerService customers;

    @Test
    void addCustomer_assignsUuid() {
        Customer saved = customers.addCustomer(new Customer(null, "Sara"));
        assertEquals(saved.id, UUID.fromString(saved.id).toString());
    }

    @Test
    void getAllCustomers_returnsBoth() {
        customers.addCustomer(new Customer(null, "Sara"));
        customers.addCustomer(new Customer(null, "Ali"));
        assertEquals(2, customers.getAllCustomers().size());
    }

    @Test
    void getCustomer_knownId_returnsCustomer() {
        Customer saved = customers.addCustomer(new Customer(null, "Sara"));
        assertEquals("Sara", customers.getCustomer(saved.id).name);
    }

    @Test
    void getCustomer_unknownId_throwsNotFound() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> customers.getCustomer("missing"));
        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void customerExists_knownId_returnsTrue() {
        Customer saved = customers.addCustomer(new Customer(null, "Sara"));
        assertTrue(customers.customerExists(saved.id));
    }

    @Test
    void customerExists_unknownId_returnsFalse() {
        assertFalse(customers.customerExists("missing"));
    }

    @Test
    void updateCustomer_changesNameAndKeepsId() {
        Customer saved = customers.addCustomer(new Customer(null, "Sara"));
        Customer updated = customers.updateCustomer(saved.id, new Customer(null, "Salma"));
        assertEquals(saved.id, updated.id);
        assertEquals("Salma", customers.getCustomer(saved.id).name);
    }

    @Test
    void removeCustomer_removesCustomer() {
        Customer saved = customers.addCustomer(new Customer(null, "Sara"));
        customers.removeCustomer(saved.id);
        assertFalse(customers.customerExists(saved.id));
    }

    @Test
    void findPracticeCustomer_resolvesStableKeyToUuid() {
        Customer saved = customers.addCustomer(new Customer("C001", "Sara"));
        assertEquals(saved.id, customers.findPracticeCustomer("C001").orElseThrow().id);
    }


}
