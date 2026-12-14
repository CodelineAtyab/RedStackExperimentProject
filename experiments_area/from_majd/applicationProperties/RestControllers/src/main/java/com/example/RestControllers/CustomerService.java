package com.example.RestControllers;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class CustomerService {
    private ArrayList<Customer> listOfCustomers = new ArrayList<>();

    public ArrayList<Customer> getAll() {
        return listOfCustomers;
    }

    public Optional<Customer> getById(String id) {
        return listOfCustomers.stream()
                .filter(customer -> id.equals(customer.id))
                .findFirst();
    }

    public boolean exists(String id) {
        return listOfCustomers.stream()
                .anyMatch(customer -> id.equals(customer.id));
    }

    public Customer add(Customer customer) {
        listOfCustomers.add(customer);
        return customer;
    }

    public Optional<Customer> update(String id, Customer updated) {
        Optional<Customer> found = getById(id);
        found.ifPresent(customer -> customer.name = updated.name);
        return found;
    }

    public boolean delete(String id) {
        return listOfCustomers.removeIf(customer -> id.equals(customer.id));
    }
}