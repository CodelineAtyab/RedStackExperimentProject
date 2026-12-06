
package org.example.services;

import java.util.List;
import java.util.Optional;

import org.example.Customer;
import org.example.repo.CustomerRepository;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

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

    public Optional<Customer> update(String id, Customer updated) {

        return customerRepository.findById(id)
                .map(existing -> {
                    existing.setName(updated.getName());
                    return customerRepository.save(existing);
                });
    }

    public boolean deleteOne(String id) {

        if (!customerRepository.existsById(id)) {
            return false;
        }

        customerRepository.deleteById(id);
        return true;
    }
}
