package com.redstack.jpaqueryoopdml.service;

import com.redstack.jpaqueryoopdml.model.Customer;
import com.redstack.jpaqueryoopdml.repository.CustomerRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private FeedbackService feedbackService;

    // Add default customers if they do not exist
    @PostConstruct
    public void addDefaultCustomers() {

        if (customerRepository.findByUsername("customer1") == null) {
            Customer customer1 = new Customer();
            customer1.setName("Customer One");
            customer1.setUsername("customer1");
            customerRepository.save(customer1);
        }

        if (customerRepository.findByUsername("customer2") == null) {
            Customer customer2 = new Customer();
            customer2.setName("Customer Two");
            customer2.setUsername("customer2");
            customerRepository.save(customer2);
        }
    }

    // Get customer ID from username
    public String getCustomerIdByUsername(String username) {
        Customer customer = customerRepository.findByUsername(username);

        if (customer == null) {
            return null;
        }

        return customer.getId();
    }

    // Get all customers
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    // Get customer by ID
    public Customer getSpecificCustomer(String id) {
        return customerRepository.findById(id).orElse(null);
    }

    // Add customer
    public Customer addCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    // Update customer
    public Customer updateCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    // Delete customer and linked feedback
    @Transactional
    public void deleteCustomer(String id) {
        feedbackService.deleteFeedbackByCustomerId(id);
        customerRepository.deleteById(id);
    }

    // Task #860 - Search customers by name
    public List<Customer> searchCustomersByName(String text) {
        return customerRepository.searchCustomersByName(text);
    }
}