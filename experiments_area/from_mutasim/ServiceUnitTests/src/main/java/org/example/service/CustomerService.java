package org.example.service;

import org.example.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service
public class CustomerService {
    private final InMemoryStore store;

    public CustomerService(InMemoryStore store) {
        this.store = store;
    }

    public Customer create(String name) {
        Customer item = new Customer(UUID.randomUUID().toString(), name);
        store.customers.add(item);
        return item;
    }

    public List<Customer> getAll() {
        return store.customers;
    }

    public Customer getOne(String id) {
        return store.customers.stream().filter(item -> id.equals(item.id))
                .findFirst().orElseThrow(() -> new NoSuchElementException("Customer with id " + id + " not found"));
    }

    public Customer update(String id, Customer replacement) {
        Customer existing = getOne(id);

        replacement.id = id;
        store.customers.set(store.customers.indexOf(existing), replacement);
        return replacement;
    }

    public void delete(String id) {
        if (!store.customers.removeIf(item -> id.equals(item.id))) {
            throw new NoSuchElementException("Customer with id " + id + " not found");
        }
        store.feedback.removeIf(item -> id.equals(item.customerId));
    }

    public List<Feedback> getFeedbackForCustomer(String id) {
        getOne(id);
        List<Feedback> result = new ArrayList<>();
        for (Feedback item : store.feedback) {
            if (id.equals(item.customerId)) result.add(item);
        }
        return result;
    }
}
