package com.example.PractisingReadingRequest.service;

import com.example.PractisingReadingRequest.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CustomerService {
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private int counter = 0;

    public Customer create(String name) {
        counter++;
        Customer customer = new Customer("c" + counter, name);
        customers.put(customer.getId(), customer);
        return customer;
    }

    public List<Customer> findAll() {
        return new ArrayList<>(customers.values());
    }

    public Customer findById(String id) {
        return customers.get(id);
    }

    public Customer update(String id, String name) {
        Customer customer = customers.get(id);
        if (customer == null) {
            return null;
        }
        customer.setName(name);
        return customer;
    }

    public Customer createWithId(String id, String name) {
        Customer customer = new Customer(id, name);
        customers.put(id, customer);
        return customer;
    }

    public boolean delete(String id) {
        return customers.remove(id) != null;
    }

    public void deleteAll() {
        customers.clear();
    }
}