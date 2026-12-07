package com.example.empapi.service;

import com.example.empapi.model.Customer;
import com.example.empapi.model.Feedback;
import com.example.empapi.repository.CustomerRepository;
import com.example.empapi.repository.FeedbackRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final FeedbackRepository feedbackRepository;

    public CustomerService(CustomerRepository customerRepository, FeedbackRepository feedbackRepository) {
        this.customerRepository = customerRepository;
        this.feedbackRepository = feedbackRepository;
    }

    public Customer create(Customer customer) { return customerRepository.save(customer); }
    public Customer add(Customer customer) { return customerRepository.save(customer); }
    public List<Customer> findAll() { return customerRepository.findAll(); }
    public Customer findById(String id) { return customerRepository.findById(id).orElse(null); }
    public Customer findByCode(String code) { return customerRepository.findByCode(code); }
    public List<Customer> searchByName(String text) { return customerRepository.searchByNameContaining(text); }

    public Customer update(String id, String name) {
        Customer customer = findById(id);
        if (customer != null) {
            customer.setName(name);
            return customerRepository.save(customer);
        }
        return null;
    }

    public boolean delete(String id) {
        if (!customerRepository.existsById(id)) return false;
        List<Feedback> customerFeedback = feedbackRepository.findAll().stream()
                .filter(feedback -> feedback.getCustomerId().equals(id))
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
