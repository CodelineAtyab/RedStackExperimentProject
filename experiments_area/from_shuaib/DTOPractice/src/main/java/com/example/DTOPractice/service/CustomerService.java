package com.example.DTOPractice.service;

import com.example.DTOPractice.model.Customer;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class CustomerService {
    private final Map<String, Customer> customers = new HashMap<>();
    private int counter = 0;

    public Customer create(String name) {
        counter++;
        Customer customer = new Customer("c" + counter, name);
        customers.put(customer.getId(), customer);
        return customer;
    }

    public Customer findById(String id) {
        return customers.get(id);
    }
}