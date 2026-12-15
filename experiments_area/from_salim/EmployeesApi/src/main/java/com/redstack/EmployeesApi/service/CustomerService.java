package com.redstack.EmployeesApi.service;

import com.redstack.EmployeesApi.model.Customer;
import com.redstack.EmployeesApi.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {
    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public Optional<Customer> getCustomerById(String id) {
        return customerRepository.findById(id);
    }

    public Customer createCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public Optional<Customer> updateCustomer(String id, Customer replacement) {
        return customerRepository.findById(id).map(customer -> {
            customer.setName(replacement.getName());
            return customerRepository.save(customer);
        });
    }

    public Optional<Customer> deleteCustomer(String id) {
        return customerRepository.findById(id).map(customer -> {
            customerRepository.delete(customer);
            return customer;
        });
    }
    public List<Customer> searchByName(String text) {
        return customerRepository.searchByName(text);
    }
}
