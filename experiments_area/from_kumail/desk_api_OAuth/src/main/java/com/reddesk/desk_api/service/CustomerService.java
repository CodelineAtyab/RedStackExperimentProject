package com.reddesk.desk_api.service;

import com.reddesk.desk_api.model.Customer;
import com.reddesk.desk_api.model.Feedback;
import com.reddesk.desk_api.repository.CustomerRepository;
import com.reddesk.desk_api.repository.FeedbackRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerService.class);

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public List<Customer> searchCustomersByName(String text) {
        log.debug("Searching customers containing text={}", text);
        List<Customer> results = customerRepository.searchByNameContaining(text);
        if (results.isEmpty()) {
            log.warn("No customers matched search text={}", text);
        } else {
            log.info("Found {} customers matching search text={}", results.size(), text);
        }
        return results;
    }

    public Optional<Customer> getCustomerById(String id) {
        return customerRepository.findById(id);
    }

    public Customer createCustomer(String name) {
        return customerRepository.save(new Customer(name));
    }

    public Optional<Customer> updateCustomer(String id, String name) {
        Optional<Customer> existing = customerRepository.findById(id);
        if (existing.isEmpty()) {
            return Optional.empty();
        }
        Customer customer = existing.get();
        customer.name = name;
        return Optional.of(customerRepository.save(customer));
    }

    @Transactional
    public boolean deleteCustomer(String id) {
        if (!customerRepository.existsById(id)) {
            return false;
        }
        feedbackRepository.deleteByCustomerId(id);
        customerRepository.deleteById(id);
        return true;
    }

    public List<Feedback> getCustomerFeedback(String customerId) {
        return feedbackRepository.findByCustomerId(customerId);
    }
}
