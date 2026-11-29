package com.example.empapi.service;

import com.example.empapi.model.Customer;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class CustomerService {
    private final Map<String, Customer> customers = new HashMap<>();
    private int counter = 0;

    public Customer create(Customer customer) {
        counter++;
        customer.setId("c" + counter);
        customers.put(customer.getId(), customer);
        return customer;
    }

    public Customer findById(String id) {
        return customers.get(id);
    }
}
