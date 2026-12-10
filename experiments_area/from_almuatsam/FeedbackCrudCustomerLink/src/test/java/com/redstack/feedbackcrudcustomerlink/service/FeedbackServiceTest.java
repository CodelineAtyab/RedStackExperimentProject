package com.redstack.feedbackcrudcustomerlink.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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
import com.redstack.feedbackcrudcustomerlink.model.Feedback;
import com.redstack.feedbackcrudcustomerlink.model.FeedbackType;
import com.redstack.feedbackcrudcustomerlink.repository.CustomerRepository;
import com.redstack.feedbackcrudcustomerlink.repository.FeedbackRepository;

@ExtendWith(MockitoExtension.class)
class FeedbackServiceTest {

    private static final String UNKNOWN_ID = "does-not-exist";
    private static final String CUSTOMER_ID = "c1";

    @Mock
    private FeedbackRepository feedbackRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private FeedbackService feedbackService;

    private Customer newCustomer(String id, String name) {
        Customer customer = new Customer(name);
        customer.id = id;
        return customer;
    }

    private Feedback newFeedback(String id, String message, Customer customer, FeedbackType type) {
        Feedback feedback = new Feedback(message, customer, type);
        feedback.id = id;
        return feedback;
    }

    private void assertStatus(Throwable thrown, HttpStatus expected) {
        assertThat(thrown).isInstanceOf(ResponseStatusException.class);
        assertThat(((ResponseStatusException) thrown).getStatusCode()).isEqualTo(expected);
    }

    @Test
    @DisplayName("createFeedback links the found customer and saves")
    void createFeedback_existingCustomer_linksCustomerAndSaves() {
        Customer customer = newCustomer(CUSTOMER_ID, "Alice");
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(feedbackRepository.save(any(Feedback.class))).then(returnsFirstArg());

        Feedback created = feedbackService.createFeedback(
                newFeedback(null, "Great", null, FeedbackType.PRAISE), CUSTOMER_ID);

        assertThat(created.customer).isSameAs(customer);
        assertThat(created.message).isEqualTo("Great");
        verify(feedbackRepository).save(created);
    }

    @Test
    @DisplayName("createFeedback throws 400 and saves nothing for an unknown customer")
    void createFeedback_unknownCustomer_throwsBadRequest() {
        when(customerRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> feedbackService.createFeedback(
                newFeedback(null, "Hi", null, FeedbackType.PRAISE), UNKNOWN_ID))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.BAD_REQUEST));
        verify(feedbackRepository, never()).save(any());
    }

    @Test
    @DisplayName("createFeedback throws 400 when the customer id is missing")
    void createFeedback_nullCustomerId_throwsBadRequest() {
        assertThatThrownBy(() -> feedbackService.createFeedback(
                newFeedback(null, "Hi", null, FeedbackType.PRAISE), null))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.BAD_REQUEST));
        verifyNoInteractions(feedbackRepository);
    }

    @Test
    @DisplayName("createFeedback throws 400 and saves nothing when the type is missing")
    void createFeedback_nullType_throwsBadRequest() {
        when(customerRepository.findById(CUSTOMER_ID))
                .thenReturn(Optional.of(newCustomer(CUSTOMER_ID, "Alice")));

        assertThatThrownBy(() -> feedbackService.createFeedback(
                newFeedback(null, "Great", null, null), CUSTOMER_ID))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.BAD_REQUEST));
        verify(feedbackRepository, never()).save(any());
    }

    @Test
    @DisplayName("getAllFeedback returns everything from the repository")
    void getAllFeedback_returnsRepositoryResult() {
        List<Feedback> all = List.of(newFeedback("f1", "A", null, FeedbackType.PRAISE));
        when(feedbackRepository.findAll()).thenReturn(all);

        assertThat(feedbackService.getAllFeedback()).isEqualTo(all);
    }

    @Test
    @DisplayName("getFeedbackById returns the feedback when the id exists")
    void getFeedbackById_existingId_returnsFeedback() {
        Feedback feedback = newFeedback("f1", "Great", null, FeedbackType.PRAISE);
        when(feedbackRepository.findById("f1")).thenReturn(Optional.of(feedback));

        assertThat(feedbackService.getFeedbackById("f1")).containsSame(feedback);
    }

    @Test
    @DisplayName("getFeedbackById returns empty for an unknown id")
    void getFeedbackById_unknownId_returnsEmpty() {
        when(feedbackRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());

        assertThat(feedbackService.getFeedbackById(UNKNOWN_ID)).isEmpty();
    }

    @Test
    @DisplayName("getFeedbackByCustomerId returns the customer's feedback")
    void getFeedbackByCustomerId_existingCustomer_returnsFeedback() {
        List<Feedback> forCustomer = List.of(newFeedback("f1", "Great", null, FeedbackType.PRAISE));
        when(customerRepository.existsById(CUSTOMER_ID)).thenReturn(true);
        when(feedbackRepository.findByCustomer_Id(CUSTOMER_ID)).thenReturn(forCustomer);

        assertThat(feedbackService.getFeedbackByCustomerId(CUSTOMER_ID)).isEqualTo(forCustomer);
    }

    @Test
    @DisplayName("getFeedbackByCustomerId returns an empty list for a customer without feedback")
    void getFeedbackByCustomerId_noFeedback_returnsEmptyList() {
        when(customerRepository.existsById(CUSTOMER_ID)).thenReturn(true);
        when(feedbackRepository.findByCustomer_Id(CUSTOMER_ID)).thenReturn(List.of());

        assertThat(feedbackService.getFeedbackByCustomerId(CUSTOMER_ID)).isEmpty();
    }

    @Test
    @DisplayName("getFeedbackByCustomerId throws 404 for an unknown customer")
    void getFeedbackByCustomerId_unknownCustomer_throwsNotFound() {
        when(customerRepository.existsById(UNKNOWN_ID)).thenReturn(false);

        assertThatThrownBy(() -> feedbackService.getFeedbackByCustomerId(UNKNOWN_ID))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.NOT_FOUND));
        verify(feedbackRepository, never()).findByCustomer_Id(any());
    }

    @Test
    @DisplayName("updateFeedback changes message and type and saves")
    void updateFeedback_existingId_updatesFieldsAndSaves() {
        Customer customer = newCustomer(CUSTOMER_ID, "Alice");
        Feedback existing = newFeedback("f1", "Great", customer, FeedbackType.PRAISE);
        when(feedbackRepository.findById("f1")).thenReturn(Optional.of(existing));
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(customer));
        when(feedbackRepository.save(existing)).thenReturn(existing);

        Optional<Feedback> updated = feedbackService.updateFeedback(
                "f1", newFeedback(null, "Not so great", null, FeedbackType.COMPLAIN), CUSTOMER_ID);

        assertThat(updated).isPresent();
        assertThat(updated.get().message).isEqualTo("Not so great");
        assertThat(updated.get().type).isEqualTo(FeedbackType.COMPLAIN);
        assertThat(updated.get().id).isEqualTo("f1");
        verify(feedbackRepository).save(existing);
    }

    @Test
    @DisplayName("updateFeedback moves the feedback to another existing customer")
    void updateFeedback_otherExistingCustomer_changesCustomer() {
        Customer alice = newCustomer(CUSTOMER_ID, "Alice");
        Customer bob = newCustomer("c2", "Bob");
        Feedback existing = newFeedback("f1", "Great", alice, FeedbackType.PRAISE);
        when(feedbackRepository.findById("f1")).thenReturn(Optional.of(existing));
        when(customerRepository.findById("c2")).thenReturn(Optional.of(bob));
        when(feedbackRepository.save(existing)).thenReturn(existing);

        Optional<Feedback> updated = feedbackService.updateFeedback(
                "f1", newFeedback(null, "Great", null, FeedbackType.PRAISE), "c2");

        assertThat(updated).isPresent();
        assertThat(updated.get().customer).isSameAs(bob);
    }

    @Test
    @DisplayName("updateFeedback returns empty for an unknown feedback id")
    void updateFeedback_unknownId_returnsEmpty() {
        when(feedbackRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());

        assertThat(feedbackService.updateFeedback(
                UNKNOWN_ID, newFeedback(null, "X", null, FeedbackType.PRAISE), CUSTOMER_ID)).isEmpty();
        verify(feedbackRepository, never()).save(any());
        verifyNoInteractions(customerRepository);
    }

    @Test
    @DisplayName("updateFeedback throws 400 and keeps the original when the new customer is unknown")
    void updateFeedback_unknownCustomer_throwsBadRequest() {
        Customer alice = newCustomer(CUSTOMER_ID, "Alice");
        Feedback existing = newFeedback("f1", "Great", alice, FeedbackType.PRAISE);
        when(feedbackRepository.findById("f1")).thenReturn(Optional.of(existing));
        when(customerRepository.findById(UNKNOWN_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> feedbackService.updateFeedback(
                "f1", newFeedback(null, "X", null, FeedbackType.PRAISE), UNKNOWN_ID))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.BAD_REQUEST));
        assertThat(existing.customer).isSameAs(alice);
        verify(feedbackRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateFeedback throws 400 and keeps the original type when the type is missing")
    void updateFeedback_nullType_throwsBadRequest() {
        Customer alice = newCustomer(CUSTOMER_ID, "Alice");
        Feedback existing = newFeedback("f1", "Great", alice, FeedbackType.PRAISE);
        when(feedbackRepository.findById("f1")).thenReturn(Optional.of(existing));
        when(customerRepository.findById(CUSTOMER_ID)).thenReturn(Optional.of(alice));

        assertThatThrownBy(() -> feedbackService.updateFeedback(
                "f1", newFeedback(null, "X", null, null), CUSTOMER_ID))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.BAD_REQUEST));
        assertThat(existing.type).isEqualTo(FeedbackType.PRAISE);
        verify(feedbackRepository, never()).save(any());
    }

    @Test
    @DisplayName("deleteFeedback deletes an existing feedback and returns true")
    void deleteFeedback_existingId_deletesAndReturnsTrue() {
        when(feedbackRepository.existsById("f1")).thenReturn(true);

        assertThat(feedbackService.deleteFeedback("f1")).isTrue();
        verify(feedbackRepository).deleteById("f1");
    }

    @Test
    @DisplayName("deleteFeedback returns false and deletes nothing for an unknown id")
    void deleteFeedback_unknownId_returnsFalse() {
        when(feedbackRepository.existsById(UNKNOWN_ID)).thenReturn(false);

        assertThat(feedbackService.deleteFeedback(UNKNOWN_ID)).isFalse();
        verify(feedbackRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("deleteAllFeedback clears the repository")
    void deleteAllFeedback_callsRepository() {
        feedbackService.deleteAllFeedback();

        verify(feedbackRepository).deleteAll();
    }
}
