package com.abdullah.employees.service;

import com.abdullah.employees.Customer;
import com.abdullah.employees.repository.CustomerRepository;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class CustomerService {

    private final CustomerRepository customers;

    public CustomerService(CustomerRepository customers) {
        this.customers = customers;
    }

    public Customer addCustomer(Customer customer) {
        return customers.save(customer);
    }

    public List<Customer> getAllCustomers() {
        return customers.findAll();
    }

    public List<Customer> searchCustomers(String text) {
        String escaped = text.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_");
        return customers.findByNamePattern("%" + escaped + "%");
    }

    public Customer getCustomer(String id) {
        return findCustomer(id).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "Customer " + id + " not found"));
    }

    public Optional<Customer> findCustomer(String id) {
        return id == null ? Optional.empty() : customers.findById(id);
    }

    public Optional<Customer> findPracticeCustomer(String practiceKey) {
        return customers.findByPracticeKey(practiceKey);
    }

    public boolean customerExists(String id) {
        return id != null && customers.existsById(id);
    }

    @Transactional
    public Customer updateCustomer(String id, Customer updatedCustomer) {
        Customer customer = getCustomer(id);
        customer.name = updatedCustomer.name;
        return customers.save(customer);
    }

    @Transactional
    public void removeCustomer(String id) {
        customers.delete(getCustomer(id));
        customers.flush();
    }
}
