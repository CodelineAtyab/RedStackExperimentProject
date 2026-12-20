package com.redstack.feedbackcrudcustomerlink.service;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.redstack.feedbackcrudcustomerlink.model.Customer;
import com.redstack.feedbackcrudcustomerlink.repository.CustomerRepository;
import com.redstack.feedbackcrudcustomerlink.repository.FeedbackRepository;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    private final CustomerRepository customerRepository;
    private final FeedbackRepository feedbackRepository;

    public CustomerService(CustomerRepository customerRepository, FeedbackRepository feedbackRepository) {
        this.customerRepository = customerRepository;
        this.feedbackRepository = feedbackRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(String id) {
        return customerRepository.findById(id);
    }

    public List<Customer> searchCustomersByName(String text) {
        List<Customer> result = customerRepository.searchByName(text.trim());
        log.info("Customer search for '{}' returned {} customers", text.trim(), result.size());
        return result;
    }

    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public Optional<Customer> updateCustomer(String id, Customer request) {
        Optional<Customer> existing = customerRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        Customer customer = existing.get();
        customer.name = request.name;
        return Optional.of(customerRepository.save(customer));
    }

    public boolean deleteCustomer(String id) {
        if (!customerRepository.existsById(id)) {
            return false;
        }
        customerRepository.deleteById(id);
        return true;
    }

    public boolean customerHasFeedback(String id) {
        return feedbackRepository.existsByCustomer_Id(id);
    }
}
