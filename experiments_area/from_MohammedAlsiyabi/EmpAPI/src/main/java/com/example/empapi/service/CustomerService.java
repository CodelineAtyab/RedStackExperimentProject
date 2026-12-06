package com.example.empapi.service;

import com.example.empapi.model.Customer;
import com.example.empapi.model.Feedback;
import com.example.empapi.repository.CustomerRepository;
import com.example.empapi.repository.FeedbackRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private FeedbackRepository feedbackRepository;

    public Customer create(Customer customer) {
        return customerRepository.save(customer);
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public Customer findById(String id) {
        return customerRepository.findById(id).orElse(null);
    }

    public Customer findByCode(String code) {
        return customerRepository.findAll().stream()
                .filter((customer) -> code.equals(customer.getCode()))
                .findFirst()
                .orElse(null);
    }

    public Customer update(String id, String name) {
        Customer customer = customerRepository.findById(id).orElse(null);
        if (customer != null) {
            customer.setName(name);
            customerRepository.save(customer);
        }
        return customer;
    }

    public boolean delete(String id) {
        if (!customerRepository.existsById(id)) {
            return false;
        }
        List<Feedback> customerFeedback = feedbackRepository.findAll().stream()
                .filter((feedback) -> feedback.getCustomer().getId().equals(id))
                .toList();
        feedbackRepository.deleteAll(customerFeedback);
        customerRepository.deleteById(id);
        return true;
    }

    public void deleteAll() {
        feedbackRepository.deleteAll();
        customerRepository.deleteAll();
    }
}