package com.example.OracleJPA.service;

import com.example.OracleJPA.model.Customer;
import com.example.OracleJPA.repository.CustomerRepository;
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

    public Customer addCustomer(Customer customer) {
        customer.setId(null);
        return customerRepository.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(String id) {
        return customerRepository.findById(id).orElse(null);
    }

    public String getCustomerIdByUsername(String username) {
        Customer customer = customerRepository.findByUsername(username);

        if (customer != null) {
            return customer.getId();
        }

        return null;
    }

    public Customer updateCustomer(String id, Customer updatedCustomer) {

        Customer customer = getCustomerById(id);

        if (customer != null) {
            customer.setName(updatedCustomer.getName());
            customer.setUsername(updatedCustomer.getUsername());
            return customerRepository.save(customer);
        }

        return null;
    }

    @Transactional
    public boolean deleteCustomer(String id) {

        Customer customer = getCustomerById(id);

        if (customer != null) {
            feedbackService.deleteCustomerFeedback(id);
            customerRepository.deleteById(id);
            return true;
        }

        return false;
    }

    // serch customers-->name
    public List<Customer> searchCustomersByName(String text) {
        return customerRepository.searchCustomersByName(text);
    }
}
