package org.example.services;

import java.util.List;
import java.util.Optional;

import org.example.Customer;
import org.example.repo.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getOne(String id) {
        return customerRepository.findById(id);
    }

    public Customer create(Customer customer) {
        // Let Oracle/JPA generate the UUID
        customer.setId(null);
        return customerRepository.save(customer);
    }

    // Search customers whose name contains some text
    public List<Customer> search(String text) {
        return customerRepository.searchByName(text);
    }

    public Optional<Customer> update(String id, Customer updated) {

        Optional<Customer> existingOpt = customerRepository.findById(id);

        if (existingOpt.isEmpty()) {
            return Optional.empty();
        }

        Customer existing = existingOpt.get();
        existing.setName(updated.getName());
        Customer saved = customerRepository.save(existing);

        return Optional.of(saved);
    }

    public boolean deleteOne(String id) {

        if (!customerRepository.existsById(id)) {
            return false;
        }

        customerRepository.deleteById(id);
        return true;
    }
}