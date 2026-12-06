package com.redstack.feedbackcrudcustomerlink.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.redstack.feedbackcrudcustomerlink.model.Customer;
import com.redstack.feedbackcrudcustomerlink.repository.CustomerRepository;
import com.redstack.feedbackcrudcustomerlink.repository.FeedbackRepository;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    private static final String UNKNOWN_ID = "does-not-exist";

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private FeedbackRepository feedbackRepository;

    @InjectMocks
    private CustomerService customerService;

    private Customer newCustomer(String id, String name) {
        Customer customer = new Customer(name);
        customer.id = id;
        return customer;
    }

    @Test
    @DisplayName("createCustomer saves the customer and returns the saved entity")
    void createCustomer_validCustomer_savesAndReturns() {
        Customer input = newCustomer(null, "Alice");
        Customer saved = newCustomer("c1", "Alice");
        when(customerRepository.save(input)).thenReturn(saved);

        Customer result = customerService.createCustomer(input);

        assertThat(result).isSameAs(saved);
        verify(customerRepository).save(input);
    }

    @Test
    @DisplayName("getAllCustomers returns everything from the repository")
    void getAllCustomers_returnsRepositoryResult() {
        List<Customer> customers = List.of(newCustomer("c1", "Alice"), newCustomer("c2", "Bob"));
        when(customerRepository.findAll()).thenReturn(customers);

        assertThat(customerService.getAllCustomers()).isEqualTo(customers);
    }

    @Test
    @DisplayName("getAllCustomers returns an empty list when there are no customers")
    void getAllCustomers_noCustomers_returnsEmpty() {
        when(customerRepository.findAll()).thenReturn(List.of());

        assertThat(customerService.getAllCustomers()).isEmpty();
    }

    @Test
    @DisplayName("getCustomerById returns the customer when the id exists")
    void getCustomerById_existingId_returnsCustomer() {
        Customer customer = newCustomer("c1", "Alice");
        when(customerRepository.findById("c1")).thenReturn(Optional.of(customer));

        Optional<Customer> found = customerService.getCustomerById("c1");

        assertThat(found).containsSame(customer);
    }

    @Test
    @DisplayName("getCustomerById returns empty for an unknown id")
    void getCustomerById_unknownId_returnsEmpty() {
        when(customerRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());

        assertThat(customerService.getCustomerById(UNKNOWN_ID)).isEmpty();
    }

    @Test
    @DisplayName("updateCustomer changes the name and saves")
    void updateCustomer_existingId_updatesNameAndSaves() {
        Customer existing = newCustomer("c1", "Alice");
        when(customerRepository.findById("c1")).thenReturn(Optional.of(existing));
        when(customerRepository.save(existing)).thenReturn(existing);

        Optional<Customer> updated = customerService.updateCustomer("c1", newCustomer(null, "Alicia"));

        assertThat(updated).isPresent();
        assertThat(updated.get().name).isEqualTo("Alicia");
        assertThat(updated.get().id).isEqualTo("c1");
        verify(customerRepository).save(existing);
    }

    @Test
    @DisplayName("updateCustomer returns empty and saves nothing for an unknown id")
    void updateCustomer_unknownId_returnsEmptyAndDoesNotSave() {
        when(customerRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());

        assertThat(customerService.updateCustomer(UNKNOWN_ID, newCustomer(null, "X"))).isEmpty();
        verify(customerRepository, never()).save(any());
    }

    @Test
    @DisplayName("deleteCustomer deletes a customer without feedback and returns true")
    void deleteCustomer_existingWithoutFeedback_deletesAndReturnsTrue() {
        when(customerRepository.existsById("c1")).thenReturn(true);
        when(feedbackRepository.existsByCustomer_Id("c1")).thenReturn(false);

        assertThat(customerService.deleteCustomer("c1")).isTrue();
        verify(customerRepository).deleteById("c1");
    }

    @Test
    @DisplayName("deleteCustomer returns false for an unknown id")
    void deleteCustomer_unknownId_returnsFalse() {
        when(customerRepository.existsById(UNKNOWN_ID)).thenReturn(false);

        assertThat(customerService.deleteCustomer(UNKNOWN_ID)).isFalse();
        verify(customerRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("deleteCustomer throws 409 and deletes nothing when the customer has feedback")
    void deleteCustomer_withFeedback_throwsConflict() {
        when(customerRepository.existsById("c1")).thenReturn(true);
        when(feedbackRepository.existsByCustomer_Id("c1")).thenReturn(true);

        assertThatThrownBy(() -> customerService.deleteCustomer("c1"))
                .isInstanceOf(ResponseStatusException.class)
                .satisfies(thrown -> assertThat(((ResponseStatusException) thrown).getStatusCode())
                        .isEqualTo(HttpStatus.CONFLICT));
        verify(customerRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("customerHasFeedback is true when the repository reports feedback")
    void customerHasFeedback_withFeedback_returnsTrue() {
        when(feedbackRepository.existsByCustomer_Id("c1")).thenReturn(true);

        assertThat(customerService.customerHasFeedback("c1")).isTrue();
    }

    @Test
    @DisplayName("customerHasFeedback is false for a customer without feedback")
    void customerHasFeedback_noFeedback_returnsFalse() {
        when(feedbackRepository.existsByCustomer_Id("c1")).thenReturn(false);

        assertThat(customerService.customerHasFeedback("c1")).isFalse();
    }

    @Test
    @DisplayName("customerHasFeedback is false for an unknown customer id")
    void customerHasFeedback_unknownId_returnsFalse() {
        when(feedbackRepository.existsByCustomer_Id(UNKNOWN_ID)).thenReturn(false);

        assertThat(customerService.customerHasFeedback(UNKNOWN_ID)).isFalse();
    }
}
