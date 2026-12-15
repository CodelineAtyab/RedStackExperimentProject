package com.example.employee_api.Service;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import com.example.employee_api.Exceptions.FeedbackNotFoundException;
import com.example.employee_api.Exceptions.InvalidFeedbackCustomerException;
import com.example.employee_api.Model.Customer;
import com.example.employee_api.Model.Feedback;
import com.example.employee_api.repository.CustomerRepository;
import com.example.employee_api.repository.FeedbackRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FeedbackServiceTest {
    private CustomerRepository customerRepository;
    private FeedbackRepository feedbackRepository;
    private CustomerService customerService;
    private FeedbackService feedbackService;
    private Customer customer;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepository.class);
        feedbackRepository = mock(FeedbackRepository.class);
        customerService = new CustomerService(customerRepository);
        feedbackService = new FeedbackService(feedbackRepository, customerService);
        customer = new Customer();
        customer.id = "customer-1";
    }

    @Test
    void create_existingCustomerLinksAndSavesFeedback() {
        Feedback feedback = new Feedback();
        when(customerRepository.existsById(customer.id)).thenReturn(true);
        when(customerRepository.findById(customer.id)).thenReturn(Optional.of(customer));
        when(feedbackRepository.save(feedback)).thenReturn(feedback);

        assertSame(feedback, feedbackService.create(feedback, customer.id));
        assertSame(customer, feedback.customer);
    }

    @Test
    void create_unknownCustomerThrows() {
        when(customerRepository.existsById("unknown")).thenReturn(false);

        assertThrows(
                InvalidFeedbackCustomerException.class,
                () -> feedbackService.create(new Feedback(), "unknown"));
    }

    @Test
    void findById_unknownIdThrows() {
        when(feedbackRepository.findById("unknown")).thenReturn(Optional.empty());

        assertThrows(FeedbackNotFoundException.class, () -> feedbackService.findById("unknown"));
    }

    @Test
    void deleteByCustomerIdFetchesFeedbackThenDeletesIt() {
        List<Feedback> customerFeedback = List.of();
        when(feedbackRepository.findFeedbackForCustomer(customer.id)).thenReturn(customerFeedback);

        feedbackService.deleteByCustomerId(customer.id);

        verify(feedbackRepository).findFeedbackForCustomer(customer.id);
        verify(feedbackRepository).deleteAll(customerFeedback);
    }
}
