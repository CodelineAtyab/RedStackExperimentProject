package org.example.tests;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

import org.example.Customer;
import org.example.Feedback;
import org.example.enums.FeedbackType;
import org.example.repo.CustomerRepository;
import org.example.repo.FeedbackRepository;
import org.example.services.FeedbackService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class FeedbackServiceTest {

    private FeedbackService feedbackService;
    private FeedbackRepository feedbackRepository;
    private CustomerRepository customerRepository;

    @BeforeEach
    void setUp() {
        feedbackRepository = Mockito.mock(FeedbackRepository.class);
        customerRepository = Mockito.mock(CustomerRepository.class);

        feedbackService = new FeedbackService(
                feedbackRepository,
                customerRepository
        );
    }

    // ---------- CREATE ----------

    @Test
    void create_newFeedback_returnsSavedFeedback() {
        Customer customer = new Customer("c1", "Customer One");

        Mockito.when(customerRepository.findById("c1"))
                .thenReturn(Optional.of(customer));

        Mockito.when(feedbackRepository.save(Mockito.any(Feedback.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Feedback feedback = new Feedback(
                "f1", "Great service", FeedbackType.PRAISE, "c1"
        );

        Feedback result = feedbackService.create(feedback);

        assertSame(feedback, result);
        assertEquals("c1", result.getCustomerId());
        assertEquals("Great service", result.getMessage());
    }

    @Test
    void create_newFeedback_keepsTheType() {
        Customer customer = new Customer("c1", "Customer One");

        Mockito.when(customerRepository.findById("c1"))
                .thenReturn(Optional.of(customer));

        Mockito.when(feedbackRepository.save(Mockito.any(Feedback.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Feedback feedback = new Feedback(
                "f1", "Too slow", FeedbackType.COMPLAIN, "c1"
        );

        Feedback result = feedbackService.create(feedback);

        assertEquals(FeedbackType.COMPLAIN, result.getType());
    }

    // ---------- READ ALL ----------

    @Test
    void getAll_noFeedback_returnsEmptyList() {
        Mockito.when(feedbackRepository.findAll())
                .thenReturn(List.of());

        assertTrue(feedbackService.getAll().isEmpty());
    }

    @Test
    void getAll_existingFeedback_returnsAllFeedback() {
        List<Feedback> feedbackList = List.of(
                new Feedback("f1", "Great", FeedbackType.PRAISE, "c1"),
                new Feedback("f2", "Slow", FeedbackType.COMPLAIN, "c2")
        );

        Mockito.when(feedbackRepository.findAll())
                .thenReturn(feedbackList);

        assertEquals(2, feedbackService.getAll().size());
    }

    // ---------- READ ONE ----------

    @Test
    void getOne_existingId_returnsFeedback() {
        Feedback feedback = new Feedback(
                "f1", "Great service", FeedbackType.PRAISE, "c1"
        );

        Mockito.when(feedbackRepository.findById("f1"))
                .thenReturn(Optional.of(feedback));

        Optional<Feedback> result = feedbackService.getOne("f1");

        assertTrue(result.isPresent());
        assertSame(feedback, result.get());
    }

    @Test
    void getOne_unknownId_returnsEmpty() {
        Mockito.when(feedbackRepository.findById("99"))
                .thenReturn(Optional.empty());

        assertTrue(feedbackService.getOne("99").isEmpty());
    }

    // ---------- READ BY CUSTOMER ----------

    @Test
    void getByCustomerId_returnsOnlyThatCustomersFeedback() {
        List<Feedback> feedbackList = List.of(
                new Feedback("f1", "Great", FeedbackType.PRAISE, "c1"),
                new Feedback("f2", "Meh", FeedbackType.COMPLAIN, "c2"),
                new Feedback("f3", "Thanks", FeedbackType.PRAISE, "c1")
        );

        Mockito.when(feedbackRepository.findAll())
                .thenReturn(feedbackList);

        List<Feedback> result = feedbackService.getByCustomerId("c1");

        assertEquals(2, result.size());
        assertEquals("f1", result.get(0).getId());
        assertEquals("f3", result.get(1).getId());
    }

    @Test
    void getByCustomerId_noFeedback_returnsEmptyList() {
        Mockito.when(feedbackRepository.findAll())
                .thenReturn(List.of());

        assertTrue(feedbackService.getByCustomerId("c99").isEmpty());
    }

    // ---------- UPDATE ----------

    @Test
    void update_existingId_replacesMessageAndCustomer() {
        Customer oldCustomer = new Customer("c1", "Customer One");
        Customer newCustomer = new Customer("c2", "Customer Two");

        Feedback existing = new Feedback(
                "f1", "old", FeedbackType.PRAISE, "c1"
        );

        Mockito.when(feedbackRepository.findById("f1"))
                .thenReturn(Optional.of(existing));

        Mockito.when(customerRepository.findById("c2"))
                .thenReturn(Optional.of(newCustomer));

        Mockito.when(feedbackRepository.save(Mockito.any(Feedback.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Feedback updated = new Feedback(
                null, "new", FeedbackType.PRAISE, "c2"
        );

        Optional<Feedback> result = feedbackService.update("f1", updated);

        assertTrue(result.isPresent());
        assertEquals("f1", result.get().getId());
        assertEquals("new", result.get().getMessage());
        assertEquals("c2", result.get().getCustomerId());
    }
    @Test
    void update_existingId_replacesTheType() {
        Customer customer = new Customer("c1", "Customer One");

        Feedback existing = new Feedback(
                "f1", "old", FeedbackType.COMPLAIN, "c1"
        );

        Mockito.when(feedbackRepository.findById("f1"))
                .thenReturn(Optional.of(existing));

        // This was missing!
        Mockito.when(customerRepository.findById("c1"))
                .thenReturn(Optional.of(customer));

        Mockito.when(feedbackRepository.save(Mockito.any(Feedback.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Feedback updated = new Feedback(
                null, "new", FeedbackType.PRAISE, "c1"
        );

        Optional<Feedback> result = feedbackService.update("f1", updated);

        assertTrue(result.isPresent());
        assertEquals(FeedbackType.PRAISE, result.get().getType());
    }


    @Test
    void update_unknownId_returnsEmpty() {
        Mockito.when(feedbackRepository.findById("99"))
                .thenReturn(Optional.empty());

        Feedback updated = new Feedback(
                null, "new", FeedbackType.PRAISE, "c1"
        );

        Optional<Feedback> result = feedbackService.update("99", updated);

        assertTrue(result.isEmpty());
    }

    // ---------- DELETE ----------

    @Test
    void deleteOne_existingId_returnsTrueAndDeletes() {
        Mockito.when(feedbackRepository.existsById("f1"))
                .thenReturn(true);

        boolean deleted = feedbackService.deleteOne("f1");

        assertTrue(deleted);
        Mockito.verify(feedbackRepository).deleteById("f1");
    }

    @Test
    void deleteOne_unknownId_returnsFalse() {
        Mockito.when(feedbackRepository.existsById("99"))
                .thenReturn(false);

        boolean deleted = feedbackService.deleteOne("99");

        assertFalse(deleted);
        Mockito.verify(feedbackRepository, Mockito.never())
                .deleteById("99");
    }
}