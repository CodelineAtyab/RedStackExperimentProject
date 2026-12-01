package com.example.empapi.service;

import com.example.empapi.model.Customer;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CustomerService {
    private final Map<String, Customer> customers = new LinkedHashMap<>();
    private int counter = 0;

    public Customer create(Customer customer) {
        counter++;
        customer.setId("c" + counter);
        customers.put(customer.getId(), customer);
        return customer;
    }

    public List<Customer> findAll() {
        return new ArrayList<>(customers.values());
    }

    // Returns null when the id does not exist.
    public Customer findById(String id) {
        return customers.get(id);
    }

    // Returns null when the id does not exist.
    public Customer update(String id, String name) {
        Customer customer = customers.get(id);
        if (customer != null) {
            customer.setName(name);
        }
        return customer;
    }

    // Returns false when the id does not exist.
    public boolean delete(String id) {
        return customers.remove(id) != null;
    }

    public void deleteAll() {
        customers.clear();
    }
}
