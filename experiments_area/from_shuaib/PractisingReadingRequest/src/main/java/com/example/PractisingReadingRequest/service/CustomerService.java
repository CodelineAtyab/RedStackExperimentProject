package com.example.PractisingReadingRequest.service;

import com.example.PractisingReadingRequest.model.Customer;
import com.example.PractisingReadingRequest.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    @Autowired
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer create(String name) {
        return customerRepository.save(new Customer(name, null));
    }

    public Customer createWithUsername(String name, String username) {
        return customerRepository.save(new Customer(name, username));
    }

    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    public Customer findById(String id) {
        return customerRepository.findById(id).orElse(null);
    }

    public Customer findByUsername(String username) {
        return customerRepository.findByUsername(username);
    }

    public Customer update(String id, String name) {
        Customer customer = customerRepository.findById(id).orElse(null);
        if (customer == null) {
            return null;
        }
        customer.setName(name);
        return customerRepository.save(customer);
    }

    public boolean delete(String id) {
        if (!customerRepository.existsById(id)) {
            return false;
        }
        customerRepository.deleteById(id);
        return true;
    }

    public void deleteAll() {
        customerRepository.deleteAll();
    }

    public List<Customer> searchByName(String text) {
        return customerRepository.searchByName(text);
    }
}