package com.redstack.feedbackcrudcustomerlink.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.redstack.feedbackcrudcustomerlink.model.Customer;
import com.redstack.feedbackcrudcustomerlink.model.Feedback;
import com.redstack.feedbackcrudcustomerlink.model.FeedbackType;
import com.redstack.feedbackcrudcustomerlink.store.InMemoryDataStore;

class FeedbackServiceTest {

    private static final String UNKNOWN_ID = "does-not-exist";
    private static final String CUSTOMER_ID = "c1";

    private FeedbackService feedbackService;

    @BeforeEach
    void setUp() {
        InMemoryDataStore.customers.clear();
        InMemoryDataStore.feedbackList.clear();
        CustomerService customerService = new CustomerService();
        Customer customer = new Customer();
        customer.id = CUSTOMER_ID;
        customer.name = "Alice";
        customerService.createCustomer(customer);
        feedbackService = new FeedbackService(customerService);
    }

    private Feedback newFeedback(String id, String message, String customerId) {
        Feedback feedback = new Feedback();
        feedback.id = id;
        feedback.message = message;
        feedback.customerId = customerId;
        feedback.type = FeedbackType.PRAISE;
        return feedback;
    }

    private void assertStatus(Throwable thrown, HttpStatus expected) {
        assertThat(thrown).isInstanceOf(ResponseStatusException.class);
        assertThat(((ResponseStatusException) thrown).getStatusCode()).isEqualTo(expected);
    }

    @Test
    @DisplayName("createFeedback adds feedback for an existing customer")
    void createFeedback_existingCustomer_addsAndReturns() {
        Feedback created = feedbackService.createFeedback(newFeedback("f1", "Great", CUSTOMER_ID));

        assertThat(created.id).isEqualTo("f1");
        assertThat(feedbackService.getAllFeedback()).containsExactly(created);
    }

    @Test
    @DisplayName("createFeedback throws 400 when type is missing")
    void createFeedback_nullType_throwsBadRequest() {
        Feedback feedback = newFeedback("f1", "Great", CUSTOMER_ID);
        feedback.type = null;

        assertThatThrownBy(() -> feedbackService.createFeedback(feedback))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.BAD_REQUEST));
        assertThat(feedbackService.getAllFeedback()).isEmpty();
    }

    @Test
    @DisplayName("updateFeedback changes type")
    void updateFeedback_newType_changesType() {
        feedbackService.createFeedback(newFeedback("f1", "Great", CUSTOMER_ID));
        Feedback request = newFeedback(null, "Great", CUSTOMER_ID);
        request.type = FeedbackType.COMPLAIN;

        Optional<Feedback> updated = feedbackService.updateFeedback("f1", request);

        assertThat(updated).isPresent();
        assertThat(updated.get().type).isEqualTo(FeedbackType.COMPLAIN);
    }

    @Test
    @DisplayName("updateFeedback throws 400 when type is missing")
    void updateFeedback_nullType_throwsBadRequest() {
        feedbackService.createFeedback(newFeedback("f1", "Great", CUSTOMER_ID));
        Feedback request = newFeedback(null, "Great", CUSTOMER_ID);
        request.type = null;

        assertThatThrownBy(() -> feedbackService.updateFeedback("f1", request))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.BAD_REQUEST));
        assertThat(feedbackService.getFeedbackById("f1").get().type).isEqualTo(FeedbackType.PRAISE);
    }

    @Test
    @DisplayName("createFeedback throws 400 for unknown customer")
    void createFeedback_unknownCustomer_throwsBadRequest() {
        assertThatThrownBy(() -> feedbackService.createFeedback(newFeedback("f1", "Hi", UNKNOWN_ID)))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.BAD_REQUEST));
        assertThat(feedbackService.getAllFeedback()).isEmpty();
    }

    @Test
    @DisplayName("getFeedbackById returns feedback when id exists")
    void getFeedbackById_existingId_returnsFeedback() {
        feedbackService.createFeedback(newFeedback("f1", "Great", CUSTOMER_ID));

        Optional<Feedback> found = feedbackService.getFeedbackById("f1");

        assertThat(found).isPresent();
        assertThat(found.get().message).isEqualTo("Great");
    }

    @Test
    @DisplayName("getFeedbackById returns empty for unknown id")
    void getFeedbackById_unknownId_returnsEmpty() {
        assertThat(feedbackService.getFeedbackById(UNKNOWN_ID)).isEmpty();
    }

    @Test
    @DisplayName("getFeedbackByCustomerId returns only that customer's feedback")
    void getFeedbackByCustomerId_existingCustomer_returnsMatching() {
        feedbackService.createFeedback(newFeedback("f1", "Great", CUSTOMER_ID));

        assertThat(feedbackService.getFeedbackByCustomerId(CUSTOMER_ID))
                .extracting(feedback -> feedback.id)
                .containsExactly("f1");
    }

    @Test
    @DisplayName("getFeedbackByCustomerId returns empty list for existing customer without feedback")
    void getFeedbackByCustomerId_existingCustomerNoFeedback_returnsEmptyList() {
        assertThat(feedbackService.getFeedbackByCustomerId(CUSTOMER_ID)).isEmpty();
    }

    @Test
    @DisplayName("getFeedbackByCustomerId throws 404 for unknown customer")
    void getFeedbackByCustomerId_unknownCustomer_throwsNotFound() {
        assertThatThrownBy(() -> feedbackService.getFeedbackByCustomerId(UNKNOWN_ID))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.NOT_FOUND));
    }

    @Test
    @DisplayName("updateFeedback changes message when id and customer exist")
    void updateFeedback_existingId_updatesFields() {
        feedbackService.createFeedback(newFeedback("f1", "Great", CUSTOMER_ID));

        Optional<Feedback> updated = feedbackService.updateFeedback("f1", newFeedback(null, "Good", CUSTOMER_ID));

        assertThat(updated).isPresent();
        assertThat(updated.get().message).isEqualTo("Good");
        assertThat(updated.get().id).isEqualTo("f1");
    }

    @Test
    @DisplayName("updateFeedback moves feedback to another existing customer")
    void updateFeedback_otherExistingCustomer_changesCustomerId() {
        Customer other = new Customer();
        other.id = "c2";
        other.name = "Bob";
        InMemoryDataStore.customers.add(other);
        feedbackService.createFeedback(newFeedback("f1", "Great", CUSTOMER_ID));

        Optional<Feedback> updated = feedbackService.updateFeedback("f1", newFeedback(null, "Great", "c2"));

        assertThat(updated).isPresent();
        assertThat(updated.get().customerId).isEqualTo("c2");
        assertThat(feedbackService.getFeedbackByCustomerId(CUSTOMER_ID)).isEmpty();
    }

    @Test
    @DisplayName("updateFeedback returns empty for unknown id")
    void updateFeedback_unknownId_returnsEmpty() {
        assertThat(feedbackService.updateFeedback(UNKNOWN_ID, newFeedback(null, "X", CUSTOMER_ID))).isEmpty();
    }

    @Test
    @DisplayName("updateFeedback throws 400 when new customer is unknown")
    void updateFeedback_unknownCustomer_throwsBadRequest() {
        feedbackService.createFeedback(newFeedback("f1", "Great", CUSTOMER_ID));

        assertThatThrownBy(() -> feedbackService.updateFeedback("f1", newFeedback(null, "X", UNKNOWN_ID)))
                .satisfies(thrown -> assertStatus(thrown, HttpStatus.BAD_REQUEST));
        assertThat(feedbackService.getFeedbackById("f1").get().customerId).isEqualTo(CUSTOMER_ID);
    }

    @Test
    @DisplayName("deleteFeedback removes feedback and returns true")
    void deleteFeedback_existingId_removesAndReturnsTrue() {
        feedbackService.createFeedback(newFeedback("f1", "Great", CUSTOMER_ID));

        assertThat(feedbackService.deleteFeedback("f1")).isTrue();
        assertThat(feedbackService.getAllFeedback()).isEmpty();
    }

    @Test
    @DisplayName("deleteFeedback returns false for unknown id")
    void deleteFeedback_unknownId_returnsFalse() {
        assertThat(feedbackService.deleteFeedback(UNKNOWN_ID)).isFalse();
    }

    @Test
    @DisplayName("deleteAllFeedback clears the list")
    void deleteAllFeedback_withFeedback_clearsList() {
        feedbackService.createFeedback(newFeedback("f1", "A", CUSTOMER_ID));
        feedbackService.createFeedback(newFeedback("f2", "B", CUSTOMER_ID));

        feedbackService.deleteAllFeedback();

        assertThat(feedbackService.getAllFeedback()).isEmpty();
    }
}
