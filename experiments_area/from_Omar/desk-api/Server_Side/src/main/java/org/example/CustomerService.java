package org.example;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CustomerService {

    private final Datastore datastore;

    public CustomerService() {
        this.datastore = new Datastore();
    }

    public CustomerService(Datastore datastore) {
        this.datastore = datastore;
    }

    public List<Customer> getAllCustomers() {
        return datastore.getCustomers();
    }

    public Customer getCustomerById(String id) {
        return datastore.getCustomers().stream()
                .filter(c -> c.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Customer with ID " + id + " not found."));
    }

    public Customer createCustomer(String id, String name) {
        Customer customer = new Customer(id, name);
        datastore.getCustomers().add(customer);
        return customer;
    }

    public Customer updateCustomer(String id, String name) {
        List<Customer> customers = datastore.getCustomers();
        for (int i = 0; i < customers.size(); i++) {
            if (customers.get(i).id().equals(id)) {
                Customer updated = new Customer(id, name);
                customers.set(i, updated);
                return updated;
            }
        }
        throw new NoSuchElementException("Customer with ID " + id + " not found.");
    }

    public void deleteCustomer(String id) {
        boolean removed = datastore.getCustomers().removeIf(c -> c.id().equals(id));
        if (!removed) {
            throw new NoSuchElementException("Customer with ID " + id + " not found.");
        }
        datastore.getFeedbackList().removeIf(f -> f.customerId().equals(id));
    }
}