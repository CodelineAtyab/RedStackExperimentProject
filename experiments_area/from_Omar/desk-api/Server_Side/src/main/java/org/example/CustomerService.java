package org.example;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CustomerService {
    private final List<Customer> customers = new ArrayList<>();

    public List<Customer> getAllCustomers() {
        return customers;
    }

    public Customer getCustomerById(String id) {
        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Customer with ID " + id + " not found."));
    }

    public Customer createCustomer(String id, String name) {
        Customer customer = new Customer(id, name);
        customers.add(customer);
        return customer;
    }

    public Customer updateCustomer(String id, String name) {
        Customer existing = getCustomerById(id);
        existing.setName(name);
        return existing;
    }

    public void deleteCustomer(String id) {
        boolean removed = customers.removeIf(c -> c.getId().equals(id));
        if (!removed) {
            throw new NoSuchElementException("Customer with ID " + id + " not found.");
        }
    }
}