package org.example;

import org.example.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Customer getCustomerById(String id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Customer with ID " + id + " not found."));
    }

    public Customer createCustomer(String id, String name) {
        Customer customer = new Customer();
        customer.setName(name);
        return customerRepository.save(customer);
    }

    public Customer updateCustomer(String id, String name) {
        Customer existing = getCustomerById(id);
        existing.setName(name);
        return customerRepository.save(existing);
    }

    public void deleteCustomer(String id) {
        if (!customerRepository.existsById(id)) {
            throw new NoSuchElementException("Customer with ID " + id + " not found.");
        }
        customerRepository.deleteById(id);
    }

    public List<Customer> searchCustomers(String text) {
        return customerRepository.searchByName(text);
    }
}