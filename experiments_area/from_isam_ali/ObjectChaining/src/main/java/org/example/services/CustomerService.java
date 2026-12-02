package org.example.services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.example.Customer;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class CustomerService {

    // The customer list lives here, in memory
    private final List<Customer> customers = new ArrayList<>();

    // Spring calls this once after it creates the service, so the app starts with two customers
    // (C001 and C002) that match the two customer users. With a plain "new CustomerService()"
    // in a unit test it is NOT called, so the list starts empty.
    @PostConstruct
    public void generateDummyCustomers() {
        customers.add(new Customer("C001", "Customer One"));
        customers.add(new Customer("C002", "Customer Two"));
    }

    public List<Customer> getAll() {
        return customers;
    }

    public Optional<Customer> getOne(String id) {
        return customers.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst();
    }

    public Customer create(Customer customer) {
        customers.add(customer);
        return customer;
    }
    // Replaces the customer with this id. The id of the stored customer never changes.
    public Optional<Customer> update(String id, Customer updated) {
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).getId().equals(id)) {
                updated.setId(id);
                customers.set(i, updated);
                return Optional.of(updated);
            }
        }
        return Optional.empty();
    }
    // true if a customer was removed, false if the id did not exist
    public boolean deleteOne(String id) {
        return customers.removeIf(c -> c.getId().equals(id));
    }
}