package com.redstack.feedbackcrudcustomerlink.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.redstack.feedbackcrudcustomerlink.model.Customer;
import com.redstack.feedbackcrudcustomerlink.model.Feedback;
import com.redstack.feedbackcrudcustomerlink.store.InMemoryDataStore;

class CustomerServiceTest {

    private static final String UNKNOWN_ID = "does-not-exist";

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        InMemoryDataStore.customers.clear();
        InMemoryDataStore.feedbackList.clear();
        customerService = new CustomerService();
    }

    private Customer newCustomer(String id, String name) {
        Customer customer = new Customer();
        customer.id = id;
        customer.name = name;
        return customer;
    }

    @Test
    @DisplayName("createCustomer adds customer and returns it")
    void createCustomer_validCustomer_addsAndReturns() {
        Customer created = customerService.createCustomer(newCustomer("c1", "Alice"));

        assertThat(created.id).isEqualTo("c1");
        assertThat(customerService.getAllCustomers()).containsExactly(created);
    }

    @Test
    @DisplayName("getAllCustomers returns empty list when none exist")
    void getAllCustomers_noCustomers_returnsEmpty() {
        assertThat(customerService.getAllCustomers()).isEmpty();
    }

    @Test
    @DisplayName("getCustomerById returns customer when id exists")
    void getCustomerById_existingId_returnsCustomer() {
        customerService.createCustomer(newCustomer("c1", "Alice"));

        Optional<Customer> found = customerService.getCustomerById("c1");

        assertThat(found).isPresent();
        assertThat(found.get().name).isEqualTo("Alice");
    }

    @Test
    @DisplayName("getCustomerById returns empty for unknown id")
    void getCustomerById_unknownId_returnsEmpty() {
        assertThat(customerService.getCustomerById(UNKNOWN_ID)).isEmpty();
    }

    @Test
    @DisplayName("updateCustomer changes name when id exists")
    void updateCustomer_existingId_updatesName() {
        customerService.createCustomer(newCustomer("c1", "Alice"));

        Optional<Customer> updated = customerService.updateCustomer("c1", newCustomer(null, "Alicia"));

        assertThat(updated).isPresent();
        assertThat(updated.get().name).isEqualTo("Alicia");
        assertThat(updated.get().id).isEqualTo("c1");
    }

    @Test
    @DisplayName("updateCustomer returns empty for unknown id")
    void updateCustomer_unknownId_returnsEmpty() {
        assertThat(customerService.updateCustomer(UNKNOWN_ID, newCustomer(null, "X"))).isEmpty();
    }

    @Test
    @DisplayName("deleteCustomer removes customer and returns true")
    void deleteCustomer_existingId_removesAndReturnsTrue() {
        customerService.createCustomer(newCustomer("c1", "Alice"));

        assertThat(customerService.deleteCustomer("c1")).isTrue();
        assertThat(customerService.getAllCustomers()).isEmpty();
    }

    @Test
    @DisplayName("deleteCustomer returns false for unknown id")
    void deleteCustomer_unknownId_returnsFalse() {
        assertThat(customerService.deleteCustomer(UNKNOWN_ID)).isFalse();
    }

    @Test
    @DisplayName("customerHasFeedback is true when feedback references the customer")
    void customerHasFeedback_withFeedback_returnsTrue() {
        Feedback feedback = new Feedback();
        feedback.id = "f1";
        feedback.customerId = "c1";
        InMemoryDataStore.feedbackList.add(feedback);

        assertThat(customerService.customerHasFeedback("c1")).isTrue();
    }

    @Test
    @DisplayName("customerHasFeedback is false for existing customer without feedback")
    void customerHasFeedback_existingCustomerNoFeedback_returnsFalse() {
        customerService.createCustomer(newCustomer("c1", "Alice"));

        assertThat(customerService.customerHasFeedback("c1")).isFalse();
    }

    @Test
    @DisplayName("customerHasFeedback is false for unknown customer id")
    void customerHasFeedback_unknownId_returnsFalse() {
        assertThat(customerService.customerHasFeedback(UNKNOWN_ID)).isFalse();
    }
}
