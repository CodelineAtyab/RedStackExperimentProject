package com.example.employee_api.Service;

import java.util.List;
import java.util.Optional;

import com.example.employee_api.Exceptions.CustomerNotFoundException;
import com.example.employee_api.Model.Customer;
import com.example.employee_api.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    @Autowired
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    public List<Customer> searchByName(String text) {
        return customerRepository.searchByName(text);
    }

    public Customer findById(String id) {
        Optional<Customer> customer = customerRepository.findById(id);
        if (customer.isEmpty()) {
            throw new CustomerNotFoundException("Customer with ID " + id + " not found.");
        }
        return customer.get();
    }

    public Optional<Customer> findByProfileUsername(String username) {
        return customerRepository.findByProfileUsername(username);
    }

    public boolean exists(String id) {
        return customerRepository.existsById(id);
    }

    public Customer create(Customer customer) {
        return customerRepository.save(customer);
    }

    public Customer update(String id, Customer incomingCustomer) {
        Customer customer = findById(id);
        customer.name = incomingCustomer.name;
        return customerRepository.save(customer);
    }

    public void delete(String id) {
        customerRepository.delete(findById(id));
    }
}
